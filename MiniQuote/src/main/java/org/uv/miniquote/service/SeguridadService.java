package org.uv.miniquote.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.uv.miniquote.dto.request.OtpEnviarRequest;
import org.uv.miniquote.dto.request.OtpVerificarRequest;
import org.uv.miniquote.dto.request.RegistroClienteRequest;
import org.uv.miniquote.dto.response.*;
import org.uv.miniquote.entity.Cliente;
import org.uv.miniquote.entity.OtpCode;
import org.uv.miniquote.entity.Usuario;
import org.uv.miniquote.repository.ClienteRepository;
import org.uv.miniquote.repository.OtpCodeRepository;
import org.uv.miniquote.repository.UsuarioRepository;

import java.time.LocalDateTime;
import java.util.Random;
import org.uv.miniquote.dto.LoginRequest;
import org.uv.miniquote.dto.LoginResponse;

@Service
public class SeguridadService {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;
    private final OtpCodeRepository otpCodeRepository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final Random random = new Random();

    // Config simple
    private static final int OTP_MINUTES = 5;      // OTP válido 5 min
    private static final int OTP_LENGTH = 6;

    public SeguridadService(UsuarioRepository usuarioRepository,
            ClienteRepository clienteRepository,
            OtpCodeRepository otpCodeRepository) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
        this.otpCodeRepository = otpCodeRepository;
    }

    // 1) Enviar OTP (simulado)
    public GenericResponse enviarOtp(OtpEnviarRequest request) {
        String correo = safe(request.getCorreo());
        String telefono = safe(request.getTelefono());

        if (correo.isEmpty() || telefono.isEmpty()) {
            return new GenericResponse(false, "Correo y teléfono son obligatorios");
        }

        // Si ya existe usuario con ese correo, no permitimos registrar de nuevo
        if (usuarioRepository.existsByCorreo(correo)) {
            return new GenericResponse(false, "Este correo ya está registrado");
        }

        String codigo = generarOtp();

        OtpCode otp = new OtpCode();
        otp.setCorreo(correo);
        otp.setCodigo(codigo);
        otp.setUsado(false);
        otp.setCreadoEn(LocalDateTime.now());
        otp.setExpiraEn(LocalDateTime.now().plusMinutes(OTP_MINUTES));
        otpCodeRepository.save(otp);

        // SIMULACIÓN: aquí deberías mandar email real
        System.out.println("📩 OTP para " + correo + ": " + codigo + " (expira en " + OTP_MINUTES + " min)");

        return new GenericResponse(true, "OTP enviado al correo");
    }

    // 2) Verificar OTP
    public OtpVerifyResponse verificarOtp(OtpVerificarRequest request) {
        String correo = safe(request.getCorreo());
        String codigo = safe(request.getCodigo());

        if (correo.isEmpty() || codigo.isEmpty()) {
            return new OtpVerifyResponse(false, "Correo y código son obligatorios");
        }

        OtpCode otp = otpCodeRepository
                .findTopByCorreoAndUsadoOrderByCreadoEnDesc(correo, false)
                .orElse(null);

        if (otp == null) {
            return new OtpVerifyResponse(false, "No hay OTP pendiente para este correo");
        }

        if (otp.isUsado()) {
            return new OtpVerifyResponse(false, "El OTP ya fue usado");
        }

        if (otp.getExpiraEn().isBefore(LocalDateTime.now())) {
            return new OtpVerifyResponse(false, "El OTP expiró, solicita uno nuevo");
        }

        if (!otp.getCodigo().equals(codigo)) {
            return new OtpVerifyResponse(false, "Código incorrecto");
        }

        otp.setUsado(true);
        otpCodeRepository.save(otp);

        return new OtpVerifyResponse(true, "OTP verificado correctamente");
    }

    // 3) Registro final del CLIENTE (requiere OTP verificado)
    public Object registrarCliente(RegistroClienteRequest request) {
        String correo = safe(request.getCorreo());
        String telefono = safe(request.getTelefono());
        String password = safe(request.getPassword());

        if (correo.isEmpty() || telefono.isEmpty() || password.isEmpty()) {
            return new GenericResponse(false, "Correo, teléfono y password son obligatorios");
        }

        if (usuarioRepository.existsByCorreo(correo)) {
            return new GenericResponse(false, "Este correo ya está registrado");
        }

        // Verifica que haya OTP verificado recientemente (usado=true)
        OtpCode otpUsado = otpCodeRepository
                .findTopByCorreoAndUsadoOrderByCreadoEnDesc(correo, true)
                .orElse(null);

        if (otpUsado == null) {
            return new GenericResponse(false, "Primero verifica el OTP");
        }

        // Seguridad extra: si el OTP usado ya estaba expirado, no vale
        if (otpUsado.getExpiraEn().isBefore(LocalDateTime.now())) {
            return new GenericResponse(false, "El OTP verificado ya expiró, solicita otro");
        }

        // Crear usuario CLIENTE
        Usuario u = new Usuario();
        u.setCorreo(correo);
        u.setTelefono(telefono);
        u.setPasswordHash(encoder.encode(password));
        u.setRol("CLIENTE");
        u.setCorreoVerificado(true);
        u.setActivo(false);
        u = usuarioRepository.save(u);

        // Crear perfil (Cliente)
        Cliente c = new Cliente();
        c.setUsuario(u);
        c.setNombre(safe(request.getNombre()));
        c.setApellidoPaterno(safe(request.getApellidoPaterno()));
        c.setApellidoMaterno(safe(request.getApellidoMaterno()));
        c.setPais(safe(request.getPais()));
        c.setEstado(safe(request.getEstado()));
        c.setDireccion(safe(request.getDireccion()));
        clienteRepository.save(c);

        RegistroResponse resp = new RegistroResponse();
        resp.setUserId(u.getId());
        resp.setCorreo(u.getCorreo());
        resp.setRol(u.getRol());
        return resp;
    }

    // 4) Login por correo
    public Object login(LoginRequest request) {
        String correo = safe(request.getCorreo());
        String password = safe(request.getPassword());

        if (correo.isEmpty() || password.isEmpty()) {
            return new LoginResponse(false, "Correo y password son obligatorios");
        }

        Usuario usuario = usuarioRepository.findByCorreo(correo).orElse(null);

        if (usuario == null || !encoder.matches(password, usuario.getPasswordHash())) {
            return new LoginResponse(false, "Correo o contraseña incorrectos");
        }

        // ✅ ACTIVAR USUARIO (SESION INICIADA)
        usuario.setActivo(true);
        usuarioRepository.save(usuario);

        LoginResponse resp = new LoginResponse();
        resp.setOk(true);
        resp.setMensaje("Login correcto");
        resp.setUserId(usuario.getId());
        resp.setCorreo(usuario.getCorreo());
        resp.setRol(usuario.getRol());
        resp.setOtpRequired(false);

        return resp;
    }

    public void logout(Long userId) {
        Usuario u = usuarioRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        u.setActivo(false);
        usuarioRepository.save(u);
    }

    // Helpers
    private String generarOtp() {
        int min = (int) Math.pow(10, OTP_LENGTH - 1);
        int max = (int) Math.pow(10, OTP_LENGTH) - 1;
        return String.valueOf(min + random.nextInt(max - min + 1));
    }

    private String safe(String s) {
        return s == null ? "" : s.trim();
    }

    public ClienteResponse obtenerPerfil(Long userId) {

        Cliente c = clienteRepository.findByUsuarioId(userId)
                .orElseThrow(()
                        -> new RuntimeException("Cliente no encontrado para el usuario: " + userId)
                );

        ClienteResponse response = new ClienteResponse();

        // Datos del cliente
        response.setId(c.getId());
        response.setNombre(c.getNombre());
        response.setApellidoPaterno(c.getApellidoPaterno());
        response.setApellidoMaterno(c.getApellidoMaterno());
        response.setDireccion(c.getDireccion());
        response.setEstado(c.getEstado());
        response.setPais(c.getPais());

        // Datos del usuario
        response.setCorreo(c.getUsuario().getCorreo());
        response.setTelefono(c.getUsuario().getTelefono());

        return response;
    }
}
