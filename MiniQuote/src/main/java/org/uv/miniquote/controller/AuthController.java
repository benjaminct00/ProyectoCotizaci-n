package org.uv.miniquote.controller;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.uv.miniquote.dto.LoginRequest;
import org.uv.miniquote.dto.request.OtpEnviarRequest;
import org.uv.miniquote.dto.request.OtpVerificarRequest;
import org.uv.miniquote.dto.request.RegistroClienteRequest;
import org.uv.miniquote.service.SeguridadService;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final SeguridadService seguridadService;

    public AuthController(SeguridadService seguridadService) {
        this.seguridadService = seguridadService;
    }

    @PostMapping("/otp/enviar")
    public ResponseEntity<?> enviarOtp(@RequestBody OtpEnviarRequest request) {
        return ResponseEntity.ok(seguridadService.enviarOtp(request));
    }

    @PostMapping("/otp/verificar")
    public ResponseEntity<?> verificarOtp(@RequestBody OtpVerificarRequest request) {
        return ResponseEntity.ok(seguridadService.verificarOtp(request));
    }

    @PostMapping("/registro")
    public ResponseEntity<?> registro(@RequestBody RegistroClienteRequest request) {
        return ResponseEntity.ok(seguridadService.registrarCliente(request));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {

        var response = seguridadService.login(request);

        // 👇 Si el login falla → 401
        if (response instanceof Map) {
            Object ok = ((Map<?, ?>) response).get("ok");
            if (ok instanceof Boolean && !(Boolean) ok) {
                return ResponseEntity.status(401).body(response);
            }
        }

        // 👇 Login correcto → 200
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @RequestHeader("X-USER-ID") Long userId
    ) {
        seguridadService.logout(userId);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    @GetMapping("/perfil")
    public ResponseEntity<?> verPerfil(
            @RequestHeader("X-USER-ID") Long userId
    ) {
        return ResponseEntity.ok(seguridadService.obtenerPerfil(userId));
    }
}
