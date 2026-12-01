package com.softwareventas.api.configuracion;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

@Configuration
public class CelularImagenWebConfig implements WebMvcConfigurer {

    private final Path directorioImagenes;
    private final Path directorioPerfiles;

    public CelularImagenWebConfig(
            @Value("${app.uploads.celulares-dir:./uploads/celulares}") String directorio,
            @Value("${app.uploads.perfiles-dir:./uploads/perfiles}") String directorioPerfiles) {
        this.directorioImagenes = Path.of(directorio).toAbsolutePath().normalize();
        this.directorioPerfiles = Path.of(directorioPerfiles).toAbsolutePath().normalize();
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = directorioImagenes.toUri().toString();
        if (!location.endsWith("/")) location += "/";
        registry.addResourceHandler("/uploads/celulares/**")
                .addResourceLocations(location);

        String perfilLocation = directorioPerfiles.toUri().toString();
        if (!perfilLocation.endsWith("/")) perfilLocation += "/";
        registry.addResourceHandler("/uploads/perfiles/**")
                .addResourceLocations(perfilLocation);
    }
}
