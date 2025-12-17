package org.uv.miniquote.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.uv.miniquote.dto.request.CotizacionCrearRequest;

import org.uv.miniquote.service.CotizacionService;

import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.uv.miniquote.dto.CotizacionResponse;
import org.uv.miniquote.dto.request.CotizacionDecisionRequest;
import org.uv.miniquote.entity.Cotizacion;
import org.uv.miniquote.entity.EstadoCotizacion;
import org.uv.miniquote.service.PdfService;

@RestController
@RequestMapping("/api/cotizaciones")
public class CotizacionController {

    private final CotizacionService cotizacionService;
    private final PdfService pdfService;

    public CotizacionController(CotizacionService cotizacionService, PdfService pdfService) {
        this.cotizacionService = cotizacionService;
        this.pdfService = pdfService;

    }

    // CLIENTE: crear cotización
    @PostMapping
    public ResponseEntity<CotizacionResponse> crear(
            @RequestHeader("X-USER-ID") Long clienteUserId,
            @RequestBody CotizacionCrearRequest request
    ) {
        return ResponseEntity.ok(cotizacionService.crearCotizacion(clienteUserId, request));
    }

    // CLIENTE: historial "mías"
    @GetMapping("/mias")
    public ResponseEntity<List<CotizacionResponse>> mias(
            @RequestHeader("X-USER-ID") Long clienteUserId
    ) {
        return ResponseEntity.ok(cotizacionService.misCotizaciones(clienteUserId));
    }

    // CLIENTE: ver detalle de una cotización mía
    @GetMapping("/mias/{id}")
    public ResponseEntity<CotizacionResponse> obtenerMia(
            @RequestHeader("X-USER-ID") Long clienteUserId,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(cotizacionService.obtenerMia(clienteUserId, id));
    }

    @PutMapping("/{id}/procesar")
    public ResponseEntity<CotizacionResponse> ponerEnProceso(
            @RequestHeader("X-USER-ID") Long adminUserId,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                cotizacionService.ponerEnProceso(adminUserId, id)
        );
    }

    @PutMapping("/mias/{id}/aceptar")
    public ResponseEntity<CotizacionResponse> aceptarPorCliente(
            @RequestHeader("X-USER-ID") Long clienteUserId,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                cotizacionService.aceptarPorCliente(clienteUserId, id)
        );
    }

    @PutMapping("/mias/{id}/rechazar")
    public ResponseEntity<CotizacionResponse> rechazarPorCliente(
            @RequestHeader("X-USER-ID") Long clienteUserId,
            @PathVariable Long id,
            @RequestBody(required = false) CotizacionDecisionRequest request
    ) {
        return ResponseEntity.ok(
                cotizacionService.rechazarCotizacion(clienteUserId, id, request)
        );
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> descargarPdf(
            @RequestHeader("X-USER-ID") Long userId,
            @PathVariable Long id
    ) {
        // Esto lo resolvemos en el service para validar permisos y traer la cotización completa
        Cotizacion cot = cotizacionService.obtenerCotizacionParaPdf(userId, id);

        // Solo permitir PDF si está ACEPTADA (como tu mockup)
        if (cot.getEstado() != EstadoCotizacion.ACEPTADA) {
            throw new RuntimeException("Solo se permite si está ACEPTADA");
        }

        byte[] pdf = pdfService.generarPdfCotizacion(cot);

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=cotizacion_" + id + ".pdf")
                .body(pdf);
    }

    @GetMapping("/todas")
    public ResponseEntity<List<CotizacionResponse>> listarTodas(@RequestHeader("X-USER-ID") Long adminUserId) {
        return ResponseEntity.ok(cotizacionService.listarTodas(adminUserId));
    }

    // ADMIN: ver detalle completo de una cotización
    @GetMapping("/{id}")
    public ResponseEntity<CotizacionResponse> obtenerParaAdmin(
            @RequestHeader("X-USER-ID") Long adminUserId,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                cotizacionService.obtenerParaAdmin(adminUserId, id)
        );
    }

}
