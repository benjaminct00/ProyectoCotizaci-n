package org.uv.miniquote.service;

import org.springframework.stereotype.Service;
import org.uv.miniquote.dto.request.CotizacionCrearRequest;
import org.uv.miniquote.dto.request.CotizacionDetalleRequest;
import org.uv.miniquote.entity.Cotizacion;
import org.uv.miniquote.entity.CotizacionDetalle;
import org.uv.miniquote.entity.Producto;
import org.uv.miniquote.entity.Usuario;
import org.uv.miniquote.repository.CotizacionDetalleRepository;
import org.uv.miniquote.repository.ProductoRepository;
import org.uv.miniquote.repository.UsuarioRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.uv.miniquote.dto.CotizacionDetalleResponse;
import org.uv.miniquote.dto.CotizacionResponse;
import org.uv.miniquote.dto.request.CotizacionDecisionRequest;
import org.uv.miniquote.entity.Cliente;
import org.uv.miniquote.entity.EstadoCotizacion;
import org.uv.miniquote.repository.ClienteRepository;
import org.uv.miniquote.repository.CotizacionRepository;

@Service
public class CotizacionService {

    private final CotizacionRepository cotizacionRepository;
    private final CotizacionDetalleRepository detalleRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;

    // IVA (ajústalo si ocupas otro)
    private static final BigDecimal IVA_RATE = new BigDecimal("0.16");

    public CotizacionService(CotizacionRepository cotizacionRepository,
            CotizacionDetalleRepository detalleRepository,
            ProductoRepository productoRepository,
            UsuarioRepository usuarioRepository,
            ClienteRepository clienteRepository) {
        this.cotizacionRepository = cotizacionRepository;
        this.detalleRepository = detalleRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
    }

    // CLIENTE: crear cotización (estado PENDIENTE)
    public CotizacionResponse crearCotizacion(Long clienteUserId, CotizacionCrearRequest request) {
        Usuario cliente = validarCliente(clienteUserId);

        if (request == null || request.getDetalles() == null || request.getDetalles().isEmpty()) {
            throw new RuntimeException("La cotización debe tener al menos un producto");
        }

        Cotizacion cot = new Cotizacion();
        cot.setClienteUsuario(cliente);
        cot.setEstado(EstadoCotizacion.PENDIENTE);
        cot.setDetalles(new ArrayList<>());

        BigDecimal subtotal = BigDecimal.ZERO;

        for (CotizacionDetalleRequest d : request.getDetalles()) {
            if (d.getProductoId() == null || d.getCantidad() == null || d.getCantidad() <= 0) {
                throw new RuntimeException("Detalle inválido: productoId y cantidad > 0 son obligatorios");
            }

            Producto p = productoRepository.findById(d.getProductoId())
                    .orElseThrow(() -> new RuntimeException("Producto no encontrado: " + d.getProductoId()));

            // Opcional: validar stock
            if (p.getStock() != null && p.getStock() < d.getCantidad()) {
                throw new RuntimeException("Stock insuficiente para: " + p.getDescripcion());
            }

            BigDecimal precioUnitario = p.getPrecioUnitario();
            BigDecimal totalLinea = precioUnitario.multiply(new BigDecimal(d.getCantidad()))
                    .setScale(2, RoundingMode.HALF_UP);

            CotizacionDetalle det = new CotizacionDetalle();
            det.setCotizacion(cot);
            det.setProducto(p);
            det.setCantidad(d.getCantidad());
            det.setPrecioUnitario(precioUnitario);
            det.setTotalLinea(totalLinea);

            cot.getDetalles().add(det);
            subtotal = subtotal.add(totalLinea);
        }

        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal iva = subtotal.multiply(IVA_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(iva).setScale(2, RoundingMode.HALF_UP);

        cot.setSubtotal(subtotal);
        cot.setIva(iva);
        cot.setTotal(total);

        // guarda cotización y cascada guarda detalles (si tienes cascade en Cotizacion)
        cot = cotizacionRepository.save(cot);

        return toResponse(cot);
    }

    // CLIENTE: historial "mías"
    public List<CotizacionResponse> misCotizaciones(Long clienteUserId) {
        Usuario cliente = validarCliente(clienteUserId);

        return cotizacionRepository.findByClienteUsuarioIdOrderByFechaDesc(cliente.getId())
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // CLIENTE: ver una cotización (solo si es suya)
    public CotizacionResponse obtenerMia(Long clienteUserId, Long cotizacionId) {
        Usuario cliente = validarCliente(clienteUserId);

        Cotizacion cot = cotizacionRepository.findById(cotizacionId)
                .orElseThrow(() -> new RuntimeException("Cotización no encontrada"));

        if (!cot.getClienteUsuario().getId().equals(cliente.getId())) {
            throw new RuntimeException("No autorizado: esta cotización no te pertenece");
        }

        return toResponse(cot);
    }

    // ADMIN: Aceptar cotización y descontar stock
    // CORRECCIÓN: Ahora recibe adminUserId primero, para coincidir con el Controller
    // ADMIN: poner cotización EN_PROCESO
    public CotizacionResponse ponerEnProceso(Long adminUserId, Long cotizacionId) {

        Usuario admin = validarAdmin(adminUserId);

        Cotizacion cot = cotizacionRepository.findById(cotizacionId)
                .orElseThrow(() -> new RuntimeException("Cotización no encontrada"));

        if (cot.getEstado() != EstadoCotizacion.PENDIENTE) {
            throw new RuntimeException("Solo se permite si está PENDIENTE");
        }

        cot.setEstado(EstadoCotizacion.EN_PROCESO);
        cot.setAdminUsuario(admin);

        return toResponse(cotizacionRepository.save(cot));
    }

    // ADMIN: rechazar
    public CotizacionResponse rechazarCotizacion(
            Long userId,
            Long cotizacionId,
            CotizacionDecisionRequest request
    ) {
        // Obtener usuario
        Usuario u = usuarioRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Obtener cotización
        Cotizacion cot = cotizacionRepository.findById(cotizacionId)
                .orElseThrow(() -> new RuntimeException("Cotización no encontrada"));

        boolean esAdmin = "ADMIN".equalsIgnoreCase(u.getRol());
        boolean esCliente = "CLIENTE".equalsIgnoreCase(u.getRol()) && cot.getClienteUsuario().getId().equals(u.getId());

        if (!esAdmin && !esCliente) {
            throw new RuntimeException("No autorizado para rechazar esta cotización");
        }

        // Validar estado: solo se puede rechazar si está EN_PROCESO o PENDIENTE
        if (cot.getEstado() != EstadoCotizacion.PENDIENTE
                && cot.getEstado() != EstadoCotizacion.EN_PROCESO) {
            throw new RuntimeException("Solo se permite rechazar si está PENDIENTE o EN_PROCESO");
        }

        // Cambiar estado a RECHAZADA
        cot.setEstado(EstadoCotizacion.RECHAZADA);

        // Guardar motivo si existe
        if (request != null && request.getMotivo() != null) {
            cot.setMotivoDecision(request.getMotivo());
        }

        // Asignar admin si lo rechaza un admin
        if (esAdmin) {
            cot.setAdminUsuario(u);
        }

        return toResponse(cotizacionRepository.save(cot));
    }

    // ---------------- helpers ----------------
    private Usuario validarAdmin(Long userId) {
        if (userId == null) {
            throw new RuntimeException("Falta header X-USER-ID");
        }

        Usuario u = usuarioRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!u.isActivo()) {
            throw new RuntimeException("Usuario inactivo");
        }

        if (!"ADMIN".equalsIgnoreCase(u.getRol())) {
            throw new RuntimeException("No autorizado: se requiere rol ADMIN");
        }
        return u;
    }

    private Usuario validarCliente(Long userId) {
        if (userId == null) {
            throw new RuntimeException("Falta header X-USER-ID");
        }

        Usuario u = usuarioRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!u.isActivo()) {
            throw new RuntimeException("Usuario inactivo");
        }

        if (!"CLIENTE".equalsIgnoreCase(u.getRol())) {
            throw new RuntimeException("No autorizado: se requiere rol CLIENTE");
        }
        return u;
    }

    // CLIENTE: aceptar cotización
    public CotizacionResponse aceptarPorCliente(Long clienteUserId, Long cotizacionId) {

        Usuario cliente = validarCliente(clienteUserId);

        Cotizacion cot = cotizacionRepository.findById(cotizacionId)
                .orElseThrow(() -> new RuntimeException("Cotización no encontrada"));

        if (!cot.getClienteUsuario().getId().equals(cliente.getId())) {
            throw new RuntimeException("No autorizado");
        }

        if (cot.getEstado() != EstadoCotizacion.EN_PROCESO) {
            throw new RuntimeException("Solo se permite si está EN_PROCESO");
        }

        // 🔻 DESCONTAR STOCK AQUÍ
        for (CotizacionDetalle d : cot.getDetalles()) {
            Producto p = d.getProducto();

            if (p.getStock() < d.getCantidad()) {
                throw new RuntimeException("Stock insuficiente para " + p.getDescripcion());
            }

            p.setStock(p.getStock() - d.getCantidad());
            productoRepository.save(p);
        }

        cot.setEstado(EstadoCotizacion.ACEPTADA);
        return toResponse(cotizacionRepository.save(cot));
    }

    private CotizacionResponse toResponse(Cotizacion cot) {

        CotizacionResponse r = new CotizacionResponse();

        r.setId(cot.getId());
        r.setFecha(cot.getFecha());
        r.setEstado(cot.getEstado().name());
        r.setSubtotal(cot.getSubtotal());
        r.setIva(cot.getIva());
        r.setTotal(cot.getTotal());

        Usuario u = cot.getClienteUsuario();
        r.setClienteId(u.getId());
        r.setCorreo(u.getCorreo());

        // 👇 AQUÍ la validación correcta
        completarDatosCliente(r, u);

        // =========================
        // DETALLES
        // =========================
        List<CotizacionDetalleResponse> dets = cot.getDetalles()
                .stream()
                .map(d -> {
                    CotizacionDetalleResponse dr = new CotizacionDetalleResponse();
                    dr.setProductoId(d.getProducto().getId());
                    dr.setDescripcion(d.getProducto().getDescripcion());
                    dr.setCantidad(d.getCantidad());
                    dr.setPrecioUnitario(d.getPrecioUnitario());
                    dr.setTotalLinea(d.getTotalLinea());
                    return dr;
                })
                .collect(Collectors.toList());

        r.setDetalles(dets);

        return r;
    }

    public Cotizacion obtenerCotizacionParaPdf(Long userId, Long cotizacionId) {
        if (userId == null) {
            throw new RuntimeException("Falta header X-USER-ID");
        }

        Usuario u = usuarioRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Cotizacion cot = cotizacionRepository.findById(cotizacionId)
                .orElseThrow(() -> new RuntimeException("Cotización no encontrada"));

        boolean esAdmin = "ADMIN".equalsIgnoreCase(u.getRol());
        boolean esDuenio = cot.getClienteUsuario().getId().equals(u.getId());

        if (!esAdmin && !esDuenio) {
            throw new RuntimeException("No autorizado para descargar este PDF");
        }

        // IMPORTANTE: cargar detalles para que PdfService los recorra
        cot.setDetalles(detalleRepository.findByCotizacionId(cot.getId()));
        return cot;
    }

    // ADMIN: Listar TODAS las cotizaciones (Dashboard)
    public List<CotizacionResponse> listarTodas(Long adminUserId) {
        // 1. Validar que el usuario sea ADMIN
        Usuario u = usuarioRepository.findById(adminUserId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!u.isActivo() || !"ADMIN".equalsIgnoreCase(u.getRol())) {
            throw new RuntimeException("No autorizado: Se requiere rol ADMIN");
        }

        // 2. Obtener todas las cotizaciones ordenadas
        List<Cotizacion> cotizaciones = cotizacionRepository.findAllByOrderByFechaDesc();

        // 3. Convertir a DTO (Usamos la misma lógica que en 'misCotizaciones')
        return cotizaciones.stream().map(c -> {
            CotizacionResponse resp = new CotizacionResponse();
            resp.setId(c.getId());
            resp.setFecha(c.getFecha());
            resp.setEstado(c.getEstado().name());
            resp.setTotal(c.getTotal());
            // Datos básicos del cliente para que el Admin sepa de quién es
            resp.setClienteId(c.getClienteUsuario().getId());
            resp.setSubtotal(c.getSubtotal());  // [cite: 101]
            resp.setIva(c.getIva());// [cite: 103]
            // Nota: Aquí podrías necesitar buscar el nombre del Cliente si quieres mostrarlo
            // Por simplicidad, devolvemos lo básico primero.
            return resp;
        }).collect(Collectors.toList());
    }

    public CotizacionResponse obtenerParaAdmin(Long adminUserId, Long cotizacionId) {

        Usuario admin = validarAdmin(adminUserId);

        Cotizacion cot = cotizacionRepository.findById(cotizacionId)
                .orElseThrow(() -> new RuntimeException("Cotización no encontrada"));

        // reutilizamos el mapper que YA carga detalles
        return toResponse(cot);
    }

    private void completarDatosCliente(
            CotizacionResponse r,
            Usuario u
    ) {
        if (!"CLIENTE".equalsIgnoreCase(u.getRol())) {
            return; // 👈 si no es cliente, no hacemos nada
        }

        Cliente c = clienteRepository.findByUsuarioId(u.getId())
                .orElse(null);

        if (c == null) {
            return;
        }

        r.setNombreCompleto(
                c.getNombre() + " "
                + c.getApellidoPaterno() + " "
                + c.getApellidoMaterno()
        );

        r.setPais(c.getPais());
        r.setEstadoCliente(c.getEstado());
        r.setDireccion(c.getDireccion());
    }

}
