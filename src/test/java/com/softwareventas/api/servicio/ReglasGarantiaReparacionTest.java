package com.softwareventas.api.servicio;

import com.softwareventas.api.dto.ReparacionDtos;
import com.softwareventas.api.modelo.Cliente;
import com.softwareventas.api.modelo.Reparacion;
import com.softwareventas.api.modelo.Usuario;
import com.softwareventas.api.repositorio.ClienteRepository;
import com.softwareventas.api.repositorio.ReparacionHistorialRepository;
import com.softwareventas.api.repositorio.ReparacionRepository;
import com.softwareventas.api.repositorio.UsuarioRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReglasGarantiaReparacionTest {

    @Mock private ReparacionRepository reparacionRepository;
    @Mock private ReparacionHistorialRepository historialRepository;
    @Mock private ClienteRepository clienteRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @InjectMocks private ReparacionService service;

    private Cliente cliente;
    private Usuario tecnico;
    private Reparacion garantia;

    @BeforeEach
    void setUp() {
        cliente = new Cliente();
        cliente.setIdCliente(2);
        cliente.setNombres("Cliente");
        cliente.setApellidos("Prueba");
        cliente.setActivo(true);

        tecnico = new Usuario();
        tecnico.setIdUsuario(9);
        tecnico.setUsername("tecnico");
        tecnico.setNombreCompleto("Técnico de prueba");
        tecnico.setRol(Usuario.Rol.TECNICO);

        garantia = new Reparacion();
        garantia.setIdReparacion(15L);
        garantia.setCodigo("REP-000015");
        garantia.setCliente(cliente);
        garantia.setTecnico(tecnico);
        garantia.setTipoEquipo("Celular");
        garantia.setTipoAtencion(Reparacion.TipoAtencion.GARANTIA);
        garantia.setReferenciaGarantia("B001-123");
        garantia.setDecisionGarantia(Reparacion.DecisionGarantia.PENDIENTE);
        garantia.setEstado(Reparacion.Estado.EN_DIAGNOSTICO);
    }

    @Test
    void exigeReferenciaAlRecibirEquipoPorGarantia() {
        when(clienteRepository.findById(2)).thenReturn(Optional.of(cliente));
        ReparacionDtos.CrearRequest request = new ReparacionDtos.CrearRequest();
        request.setIdCliente(2);
        request.setTipoEquipo("Celular");
        request.setFallaReportada("Se apaga solo");
        request.setTipoAtencion(Reparacion.TipoAtencion.GARANTIA);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> service.crear(request, tecnico));

        assertEquals("Para recibir un equipo por garantía, registra el comprobante o referencia de compra.", error.getMessage());
        verify(reparacionRepository, never()).saveAndFlush(any());
    }

    @Test
    void exigeDiagnosticoAntesDeAprobarLaGarantia() {
        when(reparacionRepository.findByIdReparacion(15L)).thenReturn(Optional.of(garantia));
        ReparacionDtos.AvanceRequest request = new ReparacionDtos.AvanceRequest();
        request.setEstado(Reparacion.Estado.EN_DIAGNOSTICO);
        request.setDecisionGarantia(Reparacion.DecisionGarantia.APROBADA);

        assertThrows(IllegalArgumentException.class,
                () -> service.actualizarAvance(15L, request, tecnico));

        verify(historialRepository, never()).save(any());
    }

    @Test
    void noPermiteRepararMientrasLaGarantiaSigaPendiente() {
        when(reparacionRepository.findByIdReparacion(15L)).thenReturn(Optional.of(garantia));
        ReparacionDtos.AvanceRequest request = new ReparacionDtos.AvanceRequest();
        request.setEstado(Reparacion.Estado.EN_REPARACION);
        request.setDecisionGarantia(Reparacion.DecisionGarantia.PENDIENTE);

        assertThrows(IllegalArgumentException.class,
                () -> service.actualizarAvance(15L, request, tecnico));

        verify(historialRepository, never()).save(any());
    }

    @Test
    void garantiaAprobadaNoGeneraCostoParaElCliente() {
        when(reparacionRepository.findByIdReparacion(15L)).thenReturn(Optional.of(garantia));
        when(historialRepository.findByReparacion_IdReparacionOrderByFechaDesc(15L)).thenReturn(List.of());
        ReparacionDtos.AvanceRequest request = new ReparacionDtos.AvanceRequest();
        request.setEstado(Reparacion.Estado.EN_REPARACION);
        request.setDecisionGarantia(Reparacion.DecisionGarantia.APROBADA);
        request.setDiagnostico("Falla cubierta por garantía");

        ReparacionDtos.Detalle detalle = service.actualizarAvance(15L, request, tecnico);

        assertEquals(BigDecimal.ZERO, detalle.orden().costoEstimado());
        assertEquals(BigDecimal.ZERO, detalle.orden().costoFinal());
        verify(historialRepository).save(any());
    }
}
