package org.uv.miniquote.controller;

import java.util.List;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.uv.miniquote.dto.UsuarioAdminResponse;
import org.uv.miniquote.entity.Usuario;
import org.uv.miniquote.repository.ClienteRepository;
import org.uv.miniquote.repository.UsuarioRepository;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;

    public AdminUserController(
            UsuarioRepository usuarioRepository,
            ClienteRepository clienteRepository
    ) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
    }

    @GetMapping
    public List<UsuarioAdminResponse> listarUsuarios(
            @RequestHeader("X-USER-ID") Long adminId
    ) {
        // 1. Validar ADMIN
        Usuario admin = usuarioRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (!"ADMIN".equalsIgnoreCase(admin.getRol())) {
            throw new RuntimeException("No autorizado");
        }

        // 2. Obtener clientes con su usuario
        return clienteRepository.findAll().stream().map(c -> {
            Usuario u = c.getUsuario();

            UsuarioAdminResponse r = new UsuarioAdminResponse();
            r.setId(u.getId());
            r.setNombreCompleto(
                    c.getNombre() + " "
                    + c.getApellidoPaterno() + " "
                    + (c.getApellidoMaterno() != null ? c.getApellidoMaterno() : "")
            );
            r.setCorreo(u.getCorreo());
            r.setPais(c.getPais());
            r.setEstado(c.getEstado());
            r.setActivo(u.isActivo());

            return r;
        }).collect(Collectors.toList());

    }
}
