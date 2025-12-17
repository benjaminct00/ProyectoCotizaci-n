package org.uv.miniquote.controller;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/uploads")
public class StorageController {

    // Nombre de la carpeta donde se guardarán las fotos
    private final Path fileStorageLocation = Paths.get("imagenes_subidas").toAbsolutePath().normalize();

    public StorageController() {
        try {
            // Crea la carpeta si no existe al iniciar
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("No se pudo crear el directorio de subida.", ex);
        }
    }

    // Endpoint para SUBIR la imagen
    @PostMapping("/imagen")
    public ResponseEntity<String> subirImagen(@RequestParam("file") MultipartFile file) {

        // 1. Validar que no venga vacío
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("El archivo está vacío");
        }

        // 2. Validar tamaño (ej: máximo 5MB)
        long maxSize = 5 * 1024 * 1024; // 5MB
        if (file.getSize() > maxSize) {
            return ResponseEntity.badRequest().body("La imagen supera el tamaño máximo permitido (5MB)");
        }

        // 3. Validar tipo MIME (solo imágenes)
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return ResponseEntity.badRequest().body("Solo se permiten archivos de tipo imagen");
        }

        // 4. Validar extensión (extra, pero recomendable)
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null
                || !(originalFilename.endsWith(".jpg")
                || originalFilename.endsWith(".jpeg")
                || originalFilename.endsWith(".png")
                || originalFilename.endsWith(".webp"))) {

            return ResponseEntity.badRequest().body("Formato de imagen no permitido");
        }

        try {
            // 5. Generar nombre único
            String fileName = UUID.randomUUID().toString() + "_" + originalFilename;

            // 6. Ruta final
            Path targetLocation = this.fileStorageLocation.resolve(fileName);

            // 7. Guardar archivo
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // 8. Generar URL pública
            return ResponseEntity.ok(fileName);

        } catch (IOException ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Falló la subida de imagen");
        }
    }

    @GetMapping("/ver/{fileName:.+}")
    public ResponseEntity<Resource> verImagen(@PathVariable String fileName) {
        try {
            Path filePath = this.fileStorageLocation.resolve(fileName).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_TYPE, "image/jpeg")
                    .body(resource);

        } catch (Exception ex) {
            return ResponseEntity.badRequest().build();
        }
    }

}
