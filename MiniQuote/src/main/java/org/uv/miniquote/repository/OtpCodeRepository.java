package org.uv.miniquote.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.uv.miniquote.entity.OtpCode;

import java.util.Optional;

public interface OtpCodeRepository extends JpaRepository<OtpCode, Long> {

    // último OTP no usado para ese correo (para validar)
    Optional<OtpCode> findTopByCorreoAndUsadoOrderByCreadoEnDesc(String correo, boolean usado);

}
