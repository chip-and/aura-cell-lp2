package com.softwareventas.api.servicio;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.UUID;

@Service
public class PerfilImagenStorageService {

    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private final Path directorio;

    public PerfilImagenStorageService(@Value("${app.uploads.perfiles-dir:./uploads/perfiles}") String directorio) {
        this.directorio = Path.of(directorio).toAbsolutePath().normalize();
    }

    public String guardar(MultipartFile imagen) {
        if (imagen == null || imagen.isEmpty()) throw new IllegalArgumentException("Selecciona una foto de perfil.");
        if (imagen.getSize() > MAX_BYTES) throw new IllegalArgumentException("La foto supera el límite de 5 MB.");

        String extension;
        if ("image/jpeg".equalsIgnoreCase(imagen.getContentType())) extension = ".jpg";
        else if ("image/png".equalsIgnoreCase(imagen.getContentType())) extension = ".png";
        else throw new IllegalArgumentException("La foto debe estar en formato JPG o PNG.");

        try {
            byte[] contenido = imagen.getBytes();
            if (ImageIO.read(new ByteArrayInputStream(contenido)) == null) {
                throw new IllegalArgumentException("El archivo no es una imagen válida.");
            }
            Files.createDirectories(directorio);
            String nombre = UUID.randomUUID() + extension;
            Path destino = directorio.resolve(nombre).normalize();
            if (!destino.startsWith(directorio)) throw new IllegalArgumentException("La ruta de la foto no es válida.");
            Files.write(destino, contenido, StandardOpenOption.CREATE_NEW);
            return "/uploads/perfiles/" + nombre;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar la foto de perfil.", e);
        }
    }
}
