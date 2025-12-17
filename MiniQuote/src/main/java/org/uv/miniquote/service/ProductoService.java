package org.uv.miniquote.service;

import org.springframework.stereotype.Service;
import org.uv.miniquote.dto.request.ProductoRequest;
import org.uv.miniquote.dto.response.ProductoResponse;
import org.uv.miniquote.entity.Producto;
import org.uv.miniquote.entity.Usuario;
import org.uv.miniquote.repository.ProductoRepository;
import org.uv.miniquote.repository.UsuarioRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public ProductoService(ProductoRepository productoRepository, UsuarioRepository usuarioRepository) {
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    // CLIENTE y ADMIN: listar
    public List<ProductoResponse> listar() {
        return productoRepository.findAll()
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // CLIENTE y ADMIN: ver detalle
    public ProductoResponse obtenerPorId(Long id) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        return toResponse(p);
    }

    // ADMIN: crear
    public ProductoResponse crear(Long adminUserId, ProductoRequest request) {
        validarAdmin(adminUserId);

        Producto p = new Producto();
        p.setNombre(request.getNombre());
        p.setUrlImagen(request.getUrlImagen());
        p.setDescripcion(request.getDescripcion());
        p.setPrecioUnitario(request.getPrecioUnitario());
        p.setStock(request.getStock());

        p = productoRepository.save(p);
        return toResponse(p);
    }

    // ADMIN: editar
    public ProductoResponse actualizar(Long adminUserId, Long productoId, ProductoRequest request) {
        validarAdmin(adminUserId);

        Producto p = productoRepository.findById(productoId)
                .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
        p.setNombre(request.getNombre());
        p.setUrlImagen(request.getUrlImagen());
        p.setDescripcion(request.getDescripcion());
        p.setPrecioUnitario(request.getPrecioUnitario());
        p.setStock(request.getStock());

        p = productoRepository.save(p);
        return toResponse(p);
    }

    // ADMIN: eliminar
    public void eliminar(Long adminUserId, Long productoId) {
        validarAdmin(adminUserId);

        if (!productoRepository.existsById(productoId)) {
            throw new RuntimeException("Producto no encontrado");
        }
        productoRepository.deleteById(productoId);
    }

    // ---------------- helpers ----------------

    private void validarAdmin(Long userId) {
        if (userId == null) throw new RuntimeException("Falta header X-USER-ID");

        Usuario u = usuarioRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!u.isActivo()) throw new RuntimeException("Usuario inactivo");

        if (!"ADMIN".equalsIgnoreCase(u.getRol())) {
            throw new RuntimeException("No autorizado: se requiere rol ADMIN");
        }
    }

    private ProductoResponse toResponse(Producto p) {
        ProductoResponse r = new ProductoResponse();
        r.setId(p.getId());
        r.setUrlImagen(p.getUrlImagen());
        r.setNombre(p.getNombre());
        r.setDescripcion(p.getDescripcion());
        r.setPrecioUnitario(p.getPrecioUnitario());
        r.setStock(p.getStock());
        return r;
    }
}
