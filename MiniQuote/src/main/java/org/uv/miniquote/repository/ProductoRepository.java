package org.uv.miniquote.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.uv.miniquote.entity.Producto;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
}
