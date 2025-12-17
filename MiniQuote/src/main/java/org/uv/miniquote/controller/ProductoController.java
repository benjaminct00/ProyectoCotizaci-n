package org.uv.miniquote.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.uv.miniquote.dto.request.ProductoRequest;
import org.uv.miniquote.dto.response.ProductoResponse;
import org.uv.miniquote.service.ProductoService;

import java.util.List;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    // CLIENTE y ADMIN
    @GetMapping
    public ResponseEntity<List<ProductoResponse>> listar() {
        return ResponseEntity.ok(productoService.listar());
    }

    // CLIENTE y ADMIN
    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponse> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }

    // ADMIN
    @PostMapping
    public ResponseEntity<ProductoResponse> crear(
            @RequestHeader("X-USER-ID") Long adminUserId,
            @RequestBody ProductoRequest request
    ) {
        return ResponseEntity.ok(productoService.crear(adminUserId, request));
    }

    // ADMIN
    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponse> actualizar(
            @RequestHeader("X-USER-ID") Long adminUserId,
            @PathVariable Long id,
            @RequestBody ProductoRequest request
    ) {
        return ResponseEntity.ok(productoService.actualizar(adminUserId, id, request));
    }

    // ADMIN
    @DeleteMapping("/{id}")
    public ResponseEntity<?> eliminar(
            @RequestHeader("X-USER-ID") Long adminUserId,
            @PathVariable Long id
    ) {
        productoService.eliminar(adminUserId, id);
        return ResponseEntity.ok().build();
    }
    
}
