package com.softwareventas.api.servicio;

import com.softwareventas.api.dto.SolicitudReservaPublicaRequest;
import com.softwareventas.api.dto.ConfirmarPagoReservaRequest;
import com.softwareventas.api.dto.SolicitudPagoRequest;
import com.softwareventas.api.evento.SolicitudReservaCreadaEvent;
import com.softwareventas.api.modelo.Celular;
import com.softwareventas.api.modelo.SolicitudReserva;
import com.softwareventas.api.modelo.Usuario;
import com.softwareventas.api.repositorio.CelularRepository;
import com.softwareventas.api.repositorio.SolicitudReservaRepository;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.context.ApplicationEventPublisher;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SolicitudReservaServiceTest {
    private static final Validator VALIDATOR = Validation.buildDefaultValidatorFactory().getValidator();

    @Mock
    private SolicitudReservaRepository solicitudRepository;

    @Mock
    private CelularRepository celularRepository;

    @Mock
    private NotificacionService notificacionService;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private SolicitudReservaService service;

    private Celular celular;

    @BeforeEach
    void setUp() {
        celular = new Celular();
        celular.setIdCelular(42);
        celular.setModelo("Galaxy de prueba");
        celular.setStock(4);
        celular.setActivo(true);
        celular.setPrecioVenta(new BigDecimal("1299.90"));
    }

    @Test
    void guardaSolicitudPendienteNotificaAlPersonalYSinDescontarStock() {
        when(solicitudRepository.countByTelefonoAndFechaSolicitudAfter(any(), any())).thenReturn(0L);
        when(celularRepository.findById(42)).thenReturn(Optional.of(celular));
        when(solicitudRepository.save(any(SolicitudReserva.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SolicitudReservaService.SolicitudRecibida respuesta = service.crear(request(2, ""));

        ArgumentCaptor<SolicitudReserva> captor = ArgumentCaptor.forClass(SolicitudReserva.class);
        verify(solicitudRepository).save(captor.capture());
        assertEquals(SolicitudReserva.Estado.PENDIENTE, captor.getValue().getEstado());
        assertEquals("jose@example.com", captor.getValue().getEmail());
        assertEquals(new BigDecimal("2599.80"), captor.getValue().getMontoEstimado());
        assertEquals(4, celular.getStock());
        org.junit.jupiter.api.Assertions.assertNotNull(respuesta.codigoSolicitud());
        verify(notificacionService).registrarParaRoles(
                eq(Set.of(Usuario.Rol.ADMIN, Usuario.Rol.VENDEDOR)), eq("SOLICITUD_RESERVA"),
                eq("Nueva reserva pendiente de pago"), any(), eq("/ventas/reservas/index.html"));
        ArgumentCaptor<SolicitudReservaCreadaEvent> avisoCliente = ArgumentCaptor.forClass(SolicitudReservaCreadaEvent.class);
        verify(eventPublisher).publishEvent(avisoCliente.capture());
        assertEquals("51999888777", avisoCliente.getValue().telefono());
        assertEquals("Jose Perez", avisoCliente.getValue().nombreCliente());
        assertEquals(new BigDecimal("2599.80"), avisoCliente.getValue().montoEstimado());
    }

    @Test
    void rechazaCantidadMayorAlStockSinGuardarNiNotificar() {
        when(solicitudRepository.countByTelefonoAndFechaSolicitudAfter(any(), any())).thenReturn(0L);
        when(celularRepository.findById(42)).thenReturn(Optional.of(celular));

        assertThrows(SolicitudReservaService.ProductoNoDisponibleException.class,
                () -> service.crear(request(5, "")));

        verify(solicitudRepository, never()).save(any());
        verify(notificacionService, never()).registrarParaRoles(any(), any(), any(), any(), any());
        assertEquals(4, celular.getStock());
    }

    @Test
    void honeypotNoGuardaNiNotifica() {
        SolicitudReservaService.SolicitudRecibida respuesta = service.crear(request(1, "https://spam.example"));

        assertNull(respuesta.codigoSolicitud());
        verify(solicitudRepository, never()).save(any());
        verify(celularRepository, never()).findById(any());
        verify(notificacionService, never()).registrarParaRoles(any(), any(), any(), any(), any());
        verify(eventPublisher, never()).publishEvent(any(Object.class));
    }

    @Test
    void noPermiteRegistrarPedidoAntesDeVerificarPago() {
        SolicitudReserva solicitud = solicitudPendiente();
        when(solicitudRepository.findById(7)).thenReturn(Optional.of(solicitud));

        assertThrows(IllegalStateException.class,
                () -> service.actualizarEstado(7, SolicitudReserva.Estado.REGISTRADA));

        verify(solicitudRepository, never()).save(any());
    }

    @Test
    void registraElPagoSoloPorElMontoAcordadoYGuardaQuienLoVerifico() {
        SolicitudReserva solicitud = solicitudPendiente();
        solicitud.setEstado(SolicitudReserva.Estado.PENDIENTE_PAGO);
        solicitud.setMontoEsperado(new BigDecimal("100.00"));
        when(solicitudRepository.findById(7)).thenReturn(Optional.of(solicitud));
        when(solicitudRepository.save(any(SolicitudReserva.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.confirmarPago(7, new ConfirmarPagoReservaRequest(SolicitudReserva.MetodoPago.YAPE,
                new BigDecimal("100.00"), "OP-456", true), "vendedor");

        assertEquals(SolicitudReserva.Estado.PAGADA, solicitud.getEstado());
        assertEquals("vendedor", solicitud.getPagoVerificadoPor());
        assertEquals("OP-456", solicitud.getReferenciaPago());
        org.junit.jupiter.api.Assertions.assertNotNull(solicitud.getFechaPagoVerificada());
    }

    @Test
    void noConfirmaPagoPorMontoDiferenteAlAcordado() {
        SolicitudReserva solicitud = solicitudPendiente();
        solicitud.setEstado(SolicitudReserva.Estado.PENDIENTE_PAGO);
        solicitud.setMontoEsperado(new BigDecimal("100.00"));
        when(solicitudRepository.findById(7)).thenReturn(Optional.of(solicitud));

        assertThrows(IllegalArgumentException.class, () -> service.confirmarPago(7,
                new ConfirmarPagoReservaRequest(SolicitudReserva.MetodoPago.YAPE,
                        new BigDecimal("99.00"), "OP-456", true), "vendedor"));

        verify(solicitudRepository, never()).save(any());
        assertEquals(SolicitudReserva.Estado.PENDIENTE_PAGO, solicitud.getEstado());
    }

    @Test
    void noPermiteRechazarUnaSolicitudConPagoVerificado() {
        SolicitudReserva solicitud = solicitudPendiente();
        solicitud.setEstado(SolicitudReserva.Estado.PAGADA);
        when(solicitudRepository.findById(7)).thenReturn(Optional.of(solicitud));

        assertThrows(IllegalStateException.class,
                () -> service.actualizarEstado(7, SolicitudReserva.Estado.RECHAZADA));

        verify(solicitudRepository, never()).save(any());
        assertEquals(SolicitudReserva.Estado.PAGADA, solicitud.getEstado());
    }

    @Test
    void solicitarPagoGuardaMontoAcordadoAntesDePermitirConfirmarlo() {
        SolicitudReserva solicitud = solicitudPendiente();
        when(solicitudRepository.findById(7)).thenReturn(Optional.of(solicitud));
        when(solicitudRepository.save(any(SolicitudReserva.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.solicitarPago(7, new SolicitudPagoRequest(new BigDecimal("120.00")));

        assertEquals(SolicitudReserva.Estado.PENDIENTE_PAGO, solicitud.getEstado());
        assertEquals(new BigDecimal("120.00"), solicitud.getMontoEsperado());
        assertNull(solicitud.getFechaPagoVerificada());
    }

    @Test
    void validaTextoYTelefonoDelFormularioPublico() {
        SolicitudReservaPublicaRequest nombreConNumeros = new SolicitudReservaPublicaRequest(
                "Jose 123", "+51 999 888 777", null, 42, 1, null, true, "");
        SolicitudReservaPublicaRequest telefonoConLetras = new SolicitudReservaPublicaRequest(
                "Jose Perez", "+51 abc 888 777", null, 42, 1, null, true, "");
        SolicitudReservaPublicaRequest valida = request(1, "");

        assertTrue(VALIDATOR.validate(nombreConNumeros).stream()
                .anyMatch(error -> error.getPropertyPath().toString().equals("nombre")));
        assertTrue(VALIDATOR.validate(telefonoConLetras).stream()
                .anyMatch(error -> error.getPropertyPath().toString().equals("telefono")));
        assertFalse(VALIDATOR.validate(valida).stream()
                .anyMatch(error -> error.getPropertyPath().toString().equals("nombre") ||
                        error.getPropertyPath().toString().equals("telefono")));
    }

    private SolicitudReserva solicitudPendiente() {
        SolicitudReserva solicitud = new SolicitudReserva();
        solicitud.setCodigoSolicitud("RSV-TEST");
        solicitud.setNombreCliente("Jose Perez");
        solicitud.setTelefono("51999888777");
        solicitud.setCelular(celular);
        solicitud.setCantidad(1);
        solicitud.setEstado(SolicitudReserva.Estado.PENDIENTE);
        return solicitud;
    }

    private SolicitudReservaPublicaRequest request(int cantidad, String honeypot) {
        return new SolicitudReservaPublicaRequest("Jose Perez", "+51 999 888 777", " JOSE@example.com ",
                42, cantidad, "Consulta de prueba", true, honeypot);
    }
}
