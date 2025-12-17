package org.uv.miniquote.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.uv.miniquote.entity.Cotizacion;

import java.util.List;

public interface CotizacionRepository extends JpaRepository<Cotizacion, Long> {

 // Historial del cliente logueado
    List<Cotizacion> findByClienteUsuarioIdOrderByFechaDesc(Long clienteUsuarioId);

    // (Opcional) Para panel admin por estado
    List<Cotizacion> findByEstadoOrderByFechaDesc(String estado);
    
    List<Cotizacion> findAllByOrderByFechaDesc();
}
