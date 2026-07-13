package com.empresa.guias.controller;

import com.empresa.guias.model.GuiaDespacho;
import com.empresa.guias.repository.GuiaDespachoRepository;
import com.empresa.guias.service.GuiaProducer;
import com.empresa.guias.service.S3Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/guias")
public class GuiaController {

    @Autowired
    private GuiaProducer producer;

    @Autowired
    private GuiaDespachoRepository repository;

    @Autowired
    private S3Service s3Service;

    // 1. Crear guías (Envía a Cola 1)
    @PostMapping
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<String> crearGuia(@RequestBody GuiaDespacho guia) {
        guia.setFecha(LocalDate.now());
        guia.setEstado("PENDIENTE");
        producer.enviarGuia(guia);
        return ResponseEntity.ok("Guía enviada a la cola para procesamiento asíncrono.");
    }

    // 2. Subir guías generadas a S3
    @PostMapping("/s3")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<String> subirGuiaS3(@RequestParam("archivo") MultipartFile archivo) {
        String url = s3Service.subirArchivo(archivo);
        return ResponseEntity.ok("Archivo subido a S3: " + url);
    }

    // 3. Descargar guías con validación de permisos (Rol exclusivo para esto o Admin)
    @GetMapping("/{id}/descargar")
    @PreAuthorize("hasAnyRole('DownloadOnly', 'Admin')")
    public ResponseEntity<String> descargarGuia(@PathVariable Long id) {
        GuiaDespacho guia = repository.findById(id).orElseThrow();
        // Aquí retornarías el archivo real desde S3. Por ahora devolvemos la URL.
        return ResponseEntity.ok("Descargando archivo desde: " + guia.getS3Url());
    }

    // 4. Modificar o actualizar guías
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<GuiaDespacho> actualizarGuia(@PathVariable Long id, @RequestBody GuiaDespacho guiaActualizada) {
        GuiaDespacho guia = repository.findById(id).orElseThrow();
        guia.setTransportista(guiaActualizada.getTransportista());
        repository.save(guia);
        return ResponseEntity.ok(guia);
    }

    // 5. Eliminar guías específicas
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<String> eliminarGuia(@PathVariable Long id) {
        repository.deleteById(id);
        return ResponseEntity.ok("Guía eliminada correctamente");
    }

    // 6. Consultar guías por transportista y fecha
    @GetMapping("/buscar")
    @PreAuthorize("hasRole('Admin')")
    public ResponseEntity<List<GuiaDespacho>> buscarGuias(
            @RequestParam String transportista,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(repository.findByTransportistaAndFecha(transportista, fecha));
    }
}