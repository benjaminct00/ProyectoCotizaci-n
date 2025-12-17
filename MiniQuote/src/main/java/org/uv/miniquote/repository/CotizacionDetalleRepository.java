package org.uv.miniquote.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.uv.miniquote.entity.CotizacionDetalle;

import java.util.List;

public interface CotizacionDetalleRepository extends JpaRepository<CotizacionDetalle, Long> {

    List<CotizacionDetalle> findByCotizacionId(Long cotizacionId);

}
