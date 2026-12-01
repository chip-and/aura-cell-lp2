package com.softwareventas.api.servicio;

import com.softwareventas.api.dto.TrabajadorDtos;
import com.softwareventas.api.modelo.*;
import com.softwareventas.api.repositorio.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class TrabajadorService {
    private final TrabajadorRepository trabajadorRepository;
    private final PersonaRepository personaRepository;
    private final CargoTrabajadorRepository cargoRepository;
    private final AreaTrabajadorRepository areaRepository;
    private final HistorialSueldoTrabajadorRepository historialRepository;
    private final UsuarioRepository usuarioRepository;

    public TrabajadorService(TrabajadorRepository trabajadorRepository, PersonaRepository personaRepository,
                             CargoTrabajadorRepository cargoRepository, AreaTrabajadorRepository areaRepository,
                             HistorialSueldoTrabajadorRepository historialRepository, UsuarioRepository usuarioRepository) {
        this.trabajadorRepository = trabajadorRepository;
        this.personaRepository = personaRepository;
        this.cargoRepository = cargoRepository;
        this.areaRepository = areaRepository;
        this.historialRepository = historialRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<Trabajador> listar() { return trabajadorRepository.findAll(); }

    @Transactional(readOnly = true)
    public List<Trabajador> listarActivos() { return trabajadorRepository.findByActivoTrue(); }

    @Transactional(readOnly = true)
    public Trabajador obtener(Integer id) {
        return trabajadorRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Trabajador no encontrado con ID: " + id));
    }

    @Transactional(readOnly = true)
    public List<TrabajadorDtos.HistorialSueldoDto> historialSueldos(Integer id) {
        Trabajador trabajador = obtener(id);
        return historialRepository.findByTrabajador_IdTrabajadorOrderByFechaVigenciaDesc(id).stream()
            .map(h -> new TrabajadorDtos.HistorialSueldoDto(h.getIdHistorialSueldo(), h.getSueldo(), h.getFechaVigencia(),
                h.getMotivo(), h.getUsuarioRegistra() == null ? "Migración" : h.getUsuarioRegistra().getUsername(), h.getFechaRegistro()))
            .toList();
    }

    @Transactional
    public Trabajador crear(@Valid Trabajador datos, String username) {
        Persona persona = resolverPersona(datos);
        validarSinTrabajador(persona);
        datos.setPersona(persona);
        datos.setActivo(true);
        configurarCatalogos(datos);
        LocalDate vigencia = datos.getFechaVigenciaSueldo() != null ? datos.getFechaVigenciaSueldo()
            : datos.getFechaContratacion() != null ? datos.getFechaContratacion() : LocalDate.now();
        validarFechaInicial(vigencia);
        datos.setFechaVigenciaSueldo(vigencia);
        Trabajador creado = trabajadorRepository.save(datos);
        registrarSueldo(creado, username, vigencia, "Sueldo inicial");
        return creado;
    }

    @Transactional
    public Trabajador crearConPersona(@Valid TrabajadorDtos.AltaCompletaRequest request, String username) {
        PersonaNueva personaDatos = new PersonaNueva(request.persona());
        if (personaRepository.existsByDocumentos(personaDatos.documentos())) {
            throw new IllegalArgumentException("Ya existe una Persona con ese número de documento. Selecciónala en Personas existentes.");
        }
        Persona persona = new Persona();
        persona.setIdtipoDocumento(personaDatos.idtipoDocumento());
        persona.setNombre(personaDatos.nombre());
        persona.setApellido(personaDatos.apellido());
        persona.setDocumentos(personaDatos.documentos());
        persona.setTelefono(personaDatos.telefono());
        persona.setEmail(personaDatos.email());
        persona.setEstado(true);
        persona = personaRepository.save(persona);

        Trabajador trabajador = new Trabajador();
        trabajador.setPersona(persona);
        trabajador.setCargo(request.cargo().trim());
        trabajador.setArea(limpiar(request.area()));
        trabajador.setSueldo(monto(request.sueldo()));
        trabajador.setFechaContratacion(request.fechaContratacion());
        trabajador.setFechaVigenciaSueldo(request.fechaVigenciaSueldo() == null ? request.fechaContratacion() : request.fechaVigenciaSueldo());
        trabajador.setActivo(true);
        validarFechaInicial(trabajador.getFechaVigenciaSueldo());
        configurarCatalogos(trabajador);
        Trabajador creado = trabajadorRepository.save(trabajador);
        registrarSueldo(creado, username, creado.getFechaVigenciaSueldo(), "Sueldo inicial");
        return creado;
    }

    @Transactional
    public Trabajador actualizar(Integer id, @Valid Trabajador datos, String username) {
        Trabajador actual = obtener(id);
        Persona persona = resolverPersona(datos);
        if (trabajadorRepository.existsByPersona_IdPersonaAndIdTrabajadorNot(persona.getIdPersona(), id)) {
            throw new IllegalArgumentException("La persona ya está vinculada a otro trabajador");
        }
        if (!Objects.equals(actual.getPersona().getIdPersona(), persona.getIdPersona())) {
            deshabilitarWhatsapp(actual, true);
        }
        actual.setPersona(persona);
        actual.setCargo(limpiar(datos.getCargo()));
        actual.setArea(limpiar(datos.getArea()));
        configurarCatalogos(actual);
        actual.setFechaContratacion(datos.getFechaContratacion());
        actual.setActivo(datos.getActivo());
        if (!Boolean.TRUE.equals(actual.getActivo())) deshabilitarWhatsapp(actual, false);

        BigDecimal sueldoNuevo = monto(datos.getSueldo());
        if (actual.getSueldo().compareTo(sueldoNuevo) != 0) {
            LocalDate vigencia = datos.getFechaVigenciaSueldo() == null ? LocalDate.now() : datos.getFechaVigenciaSueldo();
            validarFechaCambio(id, vigencia);
            actual.setSueldo(sueldoNuevo);
            actual.setFechaVigenciaSueldo(vigencia);
            trabajadorRepository.save(actual);
            registrarSueldo(actual, username, vigencia,
                limpiar(datos.getMotivoCambioSueldo()) == null ? "Actualización de sueldo" : datos.getMotivoCambioSueldo().trim());
        }
        return trabajadorRepository.save(actual);
    }

    @Transactional
    public void desactivar(Integer id) {
        Trabajador trabajador = obtener(id);
        trabajador.setActivo(false);
        deshabilitarWhatsapp(trabajador, false);
        trabajadorRepository.save(trabajador);
    }

    private void deshabilitarWhatsapp(Trabajador trabajador, boolean borrarConsentimiento) {
        trabajador.setWhatsappNotificacionesHabilitadas(false);
        trabajador.setWhatsappDesactivadoFecha(LocalDateTime.now());
        if (borrarConsentimiento) {
            trabajador.setWhatsappConsentimientoFecha(null);
            trabajador.setWhatsappConsentimientoPor(null);
            trabajador.setWhatsappTelefonoAutorizado(null);
        }
    }

    private void configurarCatalogos(Trabajador trabajador) {
        String cargo = limpiar(trabajador.getCargo());
        if (cargo == null) throw new IllegalArgumentException("El cargo es obligatorio.");
        trabajador.setCargo(cargo);
        trabajador.setCatalogoCargo(obtenerOCrearCargo(cargo));

        String area = limpiar(trabajador.getArea());
        trabajador.setArea(area);
        trabajador.setCatalogoArea(area == null ? null : obtenerOCrearArea(area));
    }

    private CargoTrabajador obtenerOCrearCargo(String nombre) {
        return cargoRepository.findByNombreIgnoreCase(nombre).map(cargo -> {
            cargo.setActivo(true); return cargo;
        }).orElseGet(() -> {
            CargoTrabajador nuevo = new CargoTrabajador(); nuevo.setNombre(nombre); return cargoRepository.save(nuevo);
        });
    }

    private AreaTrabajador obtenerOCrearArea(String nombre) {
        return areaRepository.findByNombreIgnoreCase(nombre).map(area -> {
            area.setActivo(true); return area;
        }).orElseGet(() -> {
            AreaTrabajador nueva = new AreaTrabajador(); nueva.setNombre(nombre); return areaRepository.save(nueva);
        });
    }

    private void registrarSueldo(Trabajador trabajador, String username, LocalDate vigencia, String motivo) {
        HistorialSueldoTrabajador registro = new HistorialSueldoTrabajador();
        registro.setTrabajador(trabajador);
        registro.setSueldo(monto(trabajador.getSueldo()));
        registro.setFechaVigencia(vigencia);
        registro.setMotivo(motivo);
        registro.setUsuarioRegistra(usuarioRepository.findByUsername(username)
            .orElseThrow(() -> new EntityNotFoundException("No se encontró el usuario que registra el sueldo.")));
        historialRepository.save(registro);
    }

    private void validarFechaInicial(LocalDate fecha) {
        if (fecha == null || fecha.isAfter(LocalDate.now())) throw new IllegalArgumentException("La vigencia inicial del sueldo no puede ser una fecha futura.");
    }

    private void validarFechaCambio(Integer idTrabajador, LocalDate fecha) {
        if (fecha == null || fecha.isAfter(LocalDate.now())) throw new IllegalArgumentException("La vigencia del sueldo no puede ser una fecha futura.");
        historialRepository.findTopByTrabajador_IdTrabajadorOrderByFechaVigenciaDesc(idTrabajador).ifPresent(ultimo -> {
            if (!fecha.isAfter(ultimo.getFechaVigencia())) throw new IllegalArgumentException("La fecha de vigencia debe ser posterior al último cambio de sueldo (" + ultimo.getFechaVigencia() + ").");
        });
    }

    private void validarSinTrabajador(Persona persona) {
        if (trabajadorRepository.existsByPersona_IdPersona(persona.getIdPersona())) {
            throw new IllegalArgumentException("La persona ya tiene un registro de trabajador");
        }
    }

    private Persona resolverPersona(Trabajador trabajador) {
        if (trabajador.getPersona() == null || trabajador.getPersona().getIdPersona() == null) {
            throw new IllegalArgumentException("Selecciona una persona existente para vincularla al trabajador");
        }
        Integer idPersona = trabajador.getPersona().getIdPersona();
        return personaRepository.findById(idPersona)
            .orElseThrow(() -> new EntityNotFoundException("Persona no encontrada con ID: " + idPersona));
    }

    private BigDecimal monto(BigDecimal value) { return value == null ? BigDecimal.ZERO : value.setScale(2, java.math.RoundingMode.HALF_UP); }
    private String limpiar(String value) { return value == null || value.isBlank() ? null : value.trim(); }

    private record PersonaNueva(Integer idtipoDocumento, String nombre, String apellido, String documentos, String telefono, String email) {
        PersonaNueva(TrabajadorDtos.PersonaNuevaRequest datos) {
            this(datos.idtipoDocumento(), datos.nombre().trim(), datos.apellido().trim(), datos.documentos().trim(),
                datos.telefono() == null ? null : datos.telefono().trim(), datos.email() == null || datos.email().isBlank() ? null : datos.email().trim());
        }
    }
}
