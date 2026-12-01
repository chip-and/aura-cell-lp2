package com.softwareventas.api.controlador;

import com.softwareventas.api.servicio.PerfilImagenStorageService;
import com.softwareventas.api.servicio.PerfilService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/api/perfil")
public class PerfilController {

    private final PerfilService perfilService;
    private final PerfilImagenStorageService imagenStorageService;

    public PerfilController(PerfilService perfilService, PerfilImagenStorageService imagenStorageService) {
        this.perfilService = perfilService;
        this.imagenStorageService = imagenStorageService;
    }

    @GetMapping
    public ResponseEntity<PerfilService.PerfilResponse> obtener(Principal principal) {
        return ResponseEntity.ok(perfilService.obtenerPerfil(principal.getName()));
    }

    @PutMapping
    public ResponseEntity<?> actualizar(Principal principal,
                                        @Valid @RequestBody PerfilService.ActualizarPerfilRequest request) {
        try {
            return ResponseEntity.ok(perfilService.actualizarPerfil(principal.getName(), request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping(value = "/foto", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> subirFoto(Principal principal, @RequestParam("imagen") MultipartFile imagen) {
        try {
            String url = imagenStorageService.guardar(imagen);
            return ResponseEntity.ok(perfilService.actualizarFoto(principal.getName(), url));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/preferencias")
    public ResponseEntity<PerfilService.PreferenciasResponse> preferencias(Principal principal) {
        return ResponseEntity.ok(perfilService.obtenerPreferencias(principal.getName()));
    }

    @PutMapping("/preferencias")
    public ResponseEntity<?> actualizarPreferencias(Principal principal,
            @Valid @RequestBody PerfilService.PreferenciasRequest request) {
        try {
            return ResponseEntity.ok(perfilService.actualizarPreferencias(principal.getName(), request));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/contrasena")
    public ResponseEntity<?> cambiarContrasena(Principal principal,
            @Valid @RequestBody PerfilService.CambiarContrasenaRequest request) {
        try {
            perfilService.cambiarContrasena(principal.getName(), request);
            return ResponseEntity.ok(Map.of("mensaje", "Contraseña actualizada correctamente."));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
