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
public class CelularImagenStorageService {

    private static final int MAX_BYTES = 5 * 1024 * 1024;
    private final Path directorioImagenes;

    public CelularImagenStorageService(@Value("${app.uploads.celulares-dir:./uploads/celulares}") String directorio) {
        this.directorioImagenes = Path.of(directorio).toAbsolutePath().normalize();
    }

    public String guardar(MultipartFile imagen) {
        if (imagen == null || imagen.isEmpty()) {
            throw new IllegalArgumentException("Selecciona una imagen para subir.");
        }
        if (imagen.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("La imagen supera el límite de 5 MB.");
        }

        String tipo = imagen.getContentType();
        String extension;
        if ("image/jpeg".equalsIgnoreCase(tipo)) extension = ".jpg";
        else if ("image/png".equalsIgnoreCase(tipo)) extension = ".png";
        else throw new IllegalArgumentException("Formato no permitido. Usa una imagen JPG o PNG.");

        try {
            byte[] contenido = imagen.getBytes();
            if (ImageIO.read(new ByteArrayInputStream(contenido)) == null) {
                throw new IllegalArgumentException("El archivo seleccionado no es una imagen válida.");
            }

            Files.createDirectories(directorioImagenes);
            String nombre = UUID.randomUUID() + extension;
            Path destino = directorioImagenes.resolve(nombre).normalize();
            if (!destino.startsWith(directorioImagenes)) {
                throw new IllegalArgumentException("Ruta de imagen inválida.");
            }
            Files.write(destino, contenido, StandardOpenOption.CREATE_NEW);
            return "/uploads/celulares/" + nombre;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar la imagen del celular.", e);
        }
    }
}
