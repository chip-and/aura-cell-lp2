package com.softwareventas.api.seguridad;

import com.softwareventas.api.modelo.Usuario;
import com.softwareventas.api.repositorio.UsuarioRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Crea la cuenta administrativa inicial al arrancar, sin insertar usuarios manualmente en MySQL.
 * Solo corre la creación cuando no hay ningún administrador activo y es idempotente en reinicios.
 */
@Component
public class BootstrapAdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(BootstrapAdminInitializer.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;
    private final boolean enabled;
    private final String username;
    private final String email;
    private final String password;

    public BootstrapAdminInitializer(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            JdbcTemplate jdbcTemplate,
            @Value("${app.bootstrap-admin.enabled:true}") boolean enabled,
            @Value("${app.bootstrap-admin.username:admin}") String username,
            @Value("${app.bootstrap-admin.email:admin@example.invalid}") String email,
            @Value("${app.bootstrap-admin.password}") String password) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
        this.enabled = enabled;
        this.username = username == null ? "" : username.trim();
        this.email = email == null ? "" : email.trim();
        this.password = password == null ? "" : password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled) {
            log.info("Creación del administrador inicial desactivada por configuración.");
            return;
        }

        if (estaInicializado()) {
            log.info("La configuración del administrador inicial ya se completó anteriormente.");
            return;
        }

        if (username.length() < 3 || email.isBlank() || !email.contains("@") || password.length() < 8) {
            throw new IllegalStateException(
                    "Configuración inválida del administrador inicial. Configure usuario, correo y una contraseña de al menos 8 caracteres.");
        }
        var usuarioConfigurado = usuarioRepository.findByUsername(username);
        if (usuarioConfigurado.isPresent()) {
            Usuario adminExistente = usuarioConfigurado.get();
            if (adminExistente.getRol() != Usuario.Rol.ADMIN || !Boolean.TRUE.equals(adminExistente.getActivo())) {
                throw new IllegalStateException(
                        "La cuenta configurada para el administrador inicial existe pero no es un administrador activo. Configure otro usuario de inicio.");
            }
            adminExistente.setPassword(passwordEncoder.encode(password));
            usuarioRepository.save(adminExistente);
            marcarInicializado();
            log.info("Credenciales iniciales del administrador '{}' configuradas una sola vez.", username);
            return;
        }

        if (usuarioRepository.existsByRolAndActivoTrue(Usuario.Rol.ADMIN)) {
            marcarInicializado();
            log.info("Ya existe otro administrador activo; se conserva y no se crea una cuenta duplicada.");
            return;
        }
        if (usuarioRepository.existsByEmail(email)) {
            throw new IllegalStateException(
                    "No se pudo crear el administrador inicial: el correo configurado ya existe. Configure BOOTSTRAP_ADMIN_EMAIL.");
        }

        Usuario admin = new Usuario();
        admin.setUsername(username);
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRol(Usuario.Rol.ADMIN);
        admin.setActivo(true);
        usuarioRepository.save(admin);
        marcarInicializado();

        log.info("Administrador inicial '{}' creado correctamente. La contraseña no se muestra en los registros.", username);
    }

    private boolean estaInicializado() {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM app_bootstrap_state WHERE initialization_key = ?",
                Integer.class,
                "ADMIN_USER");
        return count != null && count > 0;
    }

    private void marcarInicializado() {
        jdbcTemplate.update(
                "INSERT INTO app_bootstrap_state (initialization_key) VALUES (?)",
                "ADMIN_USER");
    }
}
