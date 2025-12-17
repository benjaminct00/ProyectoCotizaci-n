package org.uv.miniquote.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.uv.miniquote.entity.Usuario;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreo(String correo);
    boolean existsByCorreo(String correo);

}
