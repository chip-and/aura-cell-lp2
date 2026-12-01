package com.softwareventas.api.servicio;

import com.softwareventas.api.modelo.Persona;
import com.softwareventas.api.modelo.Usuario;
import com.softwareventas.api.repositorio.PersonaRepository;
import com.softwareventas.api.repositorio.TipoDocumentoRepository;
import com.softwareventas.api.repositorio.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PersonaRepository personaRepository;

    @Autowired
    private TipoDocumentoRepository tipoDocumentoRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<Usuario> listar() { return usuarioRepository.findAll(); }

    @Transactional(readOnly = true)
    public List<Usuario> listarActivos() {
        return usuarioRepository.findAll().stream()
                .filter(usuario -> Boolean.TRUE.equals(usuario.getActivo()))
                .toList();
    }

    @Transactional(readOnly = true)
    public Usuario obtenerPorId(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado con ID: " + id));
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email);
    }

    @Transactional
    public Usuario crear(Usuario usuario) {
        if (usuario.getPassword() == null || usuario.getPassword().length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres");
        }

        usuario.setUsername(limpiar(usuario.getUsername()));
        usuario.setEmail(normalizarEmail(usuario.getEmail()));
        if (usuario.getUsername() == null || usuario.getUsername().length() < 3) {
            throw new IllegalArgumentException("El usuario debe tener al menos 3 caracteres");
        }
        if (usuario.getEmail() == null) {
            throw new IllegalArgumentException("El correo del usuario es obligatorio");
        }
        if (usuarioRepository.existsByUsername(usuario.getUsername())) {
            throw new IllegalArgumentException("Ya existe un usuario con ese nombre de acceso");
        }
        if (usuarioRepository.existsByEmail(usuario.getEmail())) {
            throw new IllegalArgumentException("Ya existe un usuario con ese correo");
        }

        Persona persona = resolverPersona(usuario.getPersona());
        if (usuarioRepository.existsByPersona_IdPersona(persona.getIdPersona())) {
            throw new IllegalArgumentException("Esta persona ya tiene una cuenta de usuario vinculada");
        }

        usuario.setPersona(persona);
        usuario.setNombreCompleto(nombreCompleto(persona));
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setActivo(true);
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario actualizar(Integer id, Usuario datos) {
        Usuario existente = obtenerPorId(id);
        String username = limpiar(datos.getUsername());
        String email = normalizarEmail(datos.getEmail());

        if (username == null || username.length() < 3) {
            throw new IllegalArgumentException("El usuario debe tener al menos 3 caracteres");
        }
        if (email == null) {
            throw new IllegalArgumentException("El correo del usuario es obligatorio");
        }
        if (usuarioRepository.existsByUsernameAndIdUsuarioNot(username, id)) {
            throw new IllegalArgumentException("Ya existe otro usuario con ese nombre de acceso");
        }
        if (usuarioRepository.existsByEmailAndIdUsuarioNot(email, id)) {
            throw new IllegalArgumentException("Ya existe otro usuario con ese correo");
        }

        if (datos.getPersona() != null) {
            Persona persona = resolverPersona(datos.getPersona());
            if (usuarioRepository.existsByPersona_IdPersonaAndIdUsuarioNot(persona.getIdPersona(), id)) {
                throw new IllegalArgumentException("Esta persona ya está vinculada a otra cuenta de usuario");
            }
            existente.setPersona(persona);
            existente.setNombreCompleto(nombreCompleto(persona));
        }

        existente.setUsername(username);
        existente.setEmail(email);
        existente.setRol(datos.getRol());
        existente.setActivo(datos.getActivo());
        return usuarioRepository.save(existente);
    }

    @Transactional
    public void cambiarPassword(Integer id, String nuevoPassword) {
        if (nuevoPassword == null || nuevoPassword.length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres");
        }
        Usuario existente = obtenerPorId(id);
        existente.setPassword(passwordEncoder.encode(nuevoPassword));
        usuarioRepository.save(existente);
    }

    @Transactional
    public void eliminar(Integer id) {
        Usuario existente = obtenerPorId(id);
        existente.setActivo(false);
        usuarioRepository.save(existente);
    }

    private Persona resolverPersona(Persona datos) {
        if (datos == null) {
            throw new IllegalArgumentException("Selecciona una persona o registra sus datos personales");
        }
        if (datos.getIdPersona() != null) {
            return personaRepository.findById(datos.getIdPersona())
                    .orElseThrow(() -> new EntityNotFoundException("Persona no encontrada con ID: " + datos.getIdPersona()));
        }

        String documento = limpiar(datos.getDocumentos());
        if (documento == null) {
            throw new IllegalArgumentException("El número de documento de la persona es obligatorio");
        }

        Optional<Persona> existente = personaRepository.findByDocumentos(documento);
        if (existente.isPresent()) {
            return existente.get();
        }

        if (datos.getIdtipoDocumento() == null || !tipoDocumentoRepository.existsById(datos.getIdtipoDocumento())) {
            throw new IllegalArgumentException("Selecciona un tipo de documento válido para la persona");
        }
        String nombre = limpiar(datos.getNombre());
        String apellido = limpiar(datos.getApellido());
        if (nombre == null || apellido == null) {
            throw new IllegalArgumentException("Los nombres y apellidos de la persona son obligatorios");
        }
        if (!nombre.matches("^[\\p{L}\\p{M}][\\p{L}\\p{M} .'-]{0,99}$")
                || !apellido.matches("^[\\p{L}\\p{M}][\\p{L}\\p{M} .'-]{0,99}$")) {
            throw new IllegalArgumentException("Nombres y apellidos solo admiten letras, espacios, apóstrofos y guiones.");
        }
        if (!documento.matches("[A-Za-z0-9.-]{6,20}")) {
            throw new IllegalArgumentException("El documento debe tener entre 6 y 20 letras o números.");
        }
        String telefono = limpiar(datos.getTelefono());
        if (telefono != null && !telefono.matches("[0-9]{7,15}")) {
            throw new IllegalArgumentException("Ingresa solo números, entre 7 y 15 dígitos.");
        }

        datos.setDocumentos(documento);
        datos.setNombre(nombre);
        datos.setApellido(apellido);
        datos.setTelefono(telefono);
        datos.setEmail(normalizarEmail(datos.getEmail()));
        datos.setEstado(true);
        return personaRepository.save(datos);
    }

    private String nombreCompleto(Persona persona) {
        String nombre = (persona.getNombre() + " " + persona.getApellido()).trim();
        return nombre.length() <= 120 ? nombre : nombre.substring(0, 120);
    }

    private String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }

    private String normalizarEmail(String email) {
        String limpio = limpiar(email);
        return limpio == null ? null : limpio.toLowerCase(Locale.ROOT);
    }
}
