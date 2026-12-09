package cl.aves.observaciones.web;

import java.nio.file.Path;
import java.nio.file.Files;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ArchivosConfig implements WebMvcConfigurer {
    private final String directorioUploads;

    public ArchivosConfig(@Value("${app.upload-dir:../uploads}") String directorioUploads) {
        this.directorioUploads = directorioUploads;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path ruta = Path.of(directorioUploads);
        if (!ruta.isAbsolute()) {
            Path directorioActual = Path.of("").toAbsolutePath();
            Path rutaConfigurada = directorioActual.resolve(ruta).normalize();
            Path uploadsEnRaiz = directorioActual.resolve("uploads");
            ruta = Files.isDirectory(rutaConfigurada) ? rutaConfigurada : uploadsEnRaiz;
        }
        String ubicacion = ruta.toAbsolutePath().normalize().toUri().toString();
        if (!ubicacion.endsWith("/")) {
            ubicacion += "/";
        }
        registry.addResourceHandler("/uploads/**").addResourceLocations(ubicacion);
    }
}