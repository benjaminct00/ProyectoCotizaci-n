package org.uv.miniquote.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.uv.miniquote.entity.Usuario;
import org.uv.miniquote.repository.UsuarioRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public DataInitializer(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public void run(String... args) {
        String adminCorreo = "admin@miniquote.com";

        if (!usuarioRepository.existsByCorreo(adminCorreo)) {
            Usuario admin = new Usuario();
            admin.setCorreo(adminCorreo);
            admin.setTelefono("0000000000");
            admin.setPasswordHash(encoder.encode("admin123")); // cámbialo si quieres
            admin.setRol("ADMIN");
            admin.setCorreoVerificado(true);
            admin.setActivo(true);

            usuarioRepository.save(admin);

            System.out.println("✅ Admin creado: " + adminCorreo + " / admin123");
        } else {
            System.out.println("ℹ️ Admin ya existe: " + adminCorreo);
        }
    }
}