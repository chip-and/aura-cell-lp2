package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.Cliente;
import com.softwareventas.api.modelo.Persona;
import com.softwareventas.api.modelo.TipoDocumento;
import com.softwareventas.api.repositorio.ClienteRepository;
import com.softwareventas.api.repositorio.PersonaRepository;
import com.softwareventas.api.repositorio.TipoDocumentoRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ClienteService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private PersonaRepository personaRepository;

    @Autowired
    private TipoDocumentoRepository tipoDocumentoRepository;

    @Transactional(readOnly = true)
    public List<TipoDocumentoOpcion> listarTiposDocumento() {
        return tipoDocumentoRepository.findAll().stream()
                .filter(tipo -> Boolean.TRUE.equals(tipo.getEstado()))
                .sorted(java.util.Comparator.comparing(TipoDocumento::getIdtipoDocumento))
                .map(tipo -> new TipoDocumentoOpcion(tipo.getIdtipoDocumento(), tipo.getDocumento()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Cliente> listarTodos() { return clienteRepository.findAll(); }

    @Transactional(readOnly = true)
    public List<Cliente> listarActivos() { return clienteRepository.findByActivoTrue(); }

    @Transactional(readOnly = true)
    public Page<Cliente> listarActivosPaginado(Pageable pageable) {
        return clienteRepository.findByActivoTrue(pageable);
    }

    @Transactional(readOnly = true)
    public Optional<Cliente> buscarPorId(Integer id) { return clienteRepository.findById(id); }

    @Transactional(readOnly = true)
    public Optional<Cliente> buscarPorNumeroDocumento(String numeroDocumento) {
        return clienteRepository.findByPersona_Documentos(numeroDocumento);
    }

    @Transactional(readOnly = true)
    public Optional<Cliente> buscarPorEmail(String email) {
        return clienteRepository.findByPersona_Email(email);
    }

    @Transactional(readOnly = true)
    public List<Cliente> buscarPorTermino(String termino) {
        return clienteRepository.buscarPorTermino(termino);
    }

    @Transactional(readOnly = true)
    public Page<Cliente> buscarPorTerminoPaginado(String termino, Pageable pageable) {
        return clienteRepository.buscarPorTermino(termino, pageable);
    }

    @Transactional
    public Cliente guardar(@Valid Cliente cliente) {
        normalizarCamposComunes(cliente);
        String documento = cliente.getNumeroDocumento();
        if (clienteRepository.existsByPersona_Documentos(documento)) {
            throw new IllegalArgumentException("Ya existe un cliente con ese número de documento");
        }

        String email = cliente.getEmail();
        if (email != null && clienteRepository.existsByPersona_Email(email)) {
            throw new IllegalArgumentException("Ya existe un cliente con ese email");
        }

        Persona persona = personaRepository.findByDocumentos(documento).orElseGet(Persona::new);
        boolean personaExistente = persona.getIdPersona() != null;
        copiarDatosPersonales(cliente, persona, personaExistente);
        persona.setEstado(true);
        cliente.setPersona(persona);
        return clienteRepository.save(cliente);
    }

    @Transactional
    public Cliente actualizar(Integer id, @Valid Cliente datos) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con id: " + id));
        normalizarCamposComunes(datos);

        String documento = datos.getNumeroDocumento();
        if (clienteRepository.existsByPersona_DocumentosAndIdClienteNot(documento, id)) {
            throw new IllegalArgumentException("Ya existe otro cliente con ese número de documento");
        }

        String email = datos.getEmail();
        if (email != null && clienteRepository.existsByPersona_EmailAndIdClienteNot(email, id)) {
            throw new IllegalArgumentException("Ya existe otro cliente con ese email");
        }

        Persona personaActual = cliente.getPersona();
        Persona persona = personaRepository.findByDocumentos(documento).orElse(personaActual);
        boolean personaCompartidaExistente = !persona.getIdPersona().equals(personaActual.getIdPersona());
        copiarDatosPersonales(datos, persona, personaCompartidaExistente);
        persona.setEstado(true);
        cliente.setPersona(persona);

        cliente.setDireccion(datos.getDireccion());
        cliente.setDistrito(datos.getDistrito());
        cliente.setProvincia(datos.getProvincia());
        cliente.setDepartamento(datos.getDepartamento());
        cliente.setActivo(datos.getActivo());
        return clienteRepository.save(cliente);
    }

    @Transactional
    public void eliminar(Integer id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente no encontrado con id: " + id));
        cliente.setActivo(false);
        clienteRepository.save(cliente);
    }

    public boolean existePorNumeroDocumento(String numeroDocumento) {
        return clienteRepository.existsByPersona_Documentos(numeroDocumento);
    }

    public boolean existePorEmail(String email) {
        return clienteRepository.existsByPersona_Email(email);
    }

    private void normalizarCamposComunes(Cliente cliente) {
        cliente.setNombres(limpiar(cliente.getNombres()));
        cliente.setApellidos(limpiar(cliente.getApellidos()));
        cliente.setNumeroDocumento(limpiar(cliente.getNumeroDocumento()));
        cliente.setEmail(normalizarEmail(cliente.getEmail()));
        cliente.setTelefono(normalizarEmail(cliente.getTelefono()));
    }

    private void copiarDatosPersonales(Cliente origen, Persona destino, boolean conservarOpcionalesVacios) {
        destino.setIdtipoDocumento(origen.getIdTipoDocumento());
        destino.setNombre(origen.getNombres());
        destino.setApellido(origen.getApellidos());
        destino.setDocumentos(origen.getNumeroDocumento());
        if (!conservarOpcionalesVacios || destino.getTelefono() == null) destino.setTelefono(origen.getTelefono());
        if (!conservarOpcionalesVacios || destino.getEmail() == null) destino.setEmail(origen.getEmail());
        if (!conservarOpcionalesVacios || destino.getFechaNacimiento() == null) destino.setFechaNacimiento(origen.getFechaNacimiento());
        if (!conservarOpcionalesVacios || destino.getGenero() == null) destino.setGenero(origen.getGenero());
    }

    private String normalizarEmail(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private String limpiar(String valor) { return valor == null ? null : valor.trim(); }

    public record TipoDocumentoOpcion(Integer id, String nombre) {}
}
