package org.uv.miniquote.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.uv.miniquote.entity.Cliente;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findByUsuarioId(Long usuarioId);

}
