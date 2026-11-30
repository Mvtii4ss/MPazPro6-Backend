package com.mpaz.backend.controlador;

import com.mpaz.backend.modelo.Usuario;
import com.mpaz.backend.repositorio.UsuarioRepository;
import com.mpaz.backend.seguridad.JwtService;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthController(
            UsuarioRepository usuarios,
            PasswordEncoder encoder,
            JwtService jwtService
    ) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    public record Credenciales(
            String usuario,
            String clave
    ) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Credenciales datos
    ) {

        if (datos.usuario() == null || datos.clave() == null) {
            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "Completa los campos")
            );
        }

        Usuario usuario = usuarios
                .findByUsuario(datos.usuario().trim())
                .orElse(null);

        if (usuario == null ||
                !encoder.matches(datos.clave(), usuario.clave)) {

            return ResponseEntity.status(401).body(
                    Map.of("mensaje", "Credenciales incorrectas")
            );
        }

        return ResponseEntity.ok(Map.of(
                "token", jwtService.generarToken(usuario),
                "usuario", usuario.usuario,
                "rol", usuario.rol
        ));
    }

    @PostMapping("/registro")
    public ResponseEntity<?> registro(
            @RequestBody Credenciales datos
    ) {

        if (datos.usuario() == null ||
                datos.usuario().trim().length() < 3 ||
                datos.usuario().trim().length() > 40) {

            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "Usuario debe tener entre 3 y 40 caracteres")
            );
        }

        if (datos.clave() == null ||
                datos.clave().length() < 8 ||
                datos.clave().getBytes(
                        java.nio.charset.StandardCharsets.UTF_8
                ).length > 72) {

            return ResponseEntity.badRequest().body(
                    Map.of("mensaje", "Contraseña debe tener al menos 8 caracteres y máximo 72 bytes")
            );
        }

        String nombre = datos.usuario().trim();

        if (usuarios.existsByUsuario(nombre)) {

            return ResponseEntity.status(409).body(
                    Map.of("mensaje", "El usuario ya existe")
            );
        }

        Usuario nuevo = new Usuario(
                nombre,
                encoder.encode(datos.clave()),
                "ESTUDIANTE"
        );

        try {
            usuarios.save(nuevo);

        } catch (DataIntegrityViolationException e) {

            return ResponseEntity.status(409).body(
                    Map.of("mensaje", "El usuario ya existe")
            );
        }

        return ResponseEntity.status(201).body(
                Map.of("mensaje", "Usuario registrado correctamente")
        );
    }
}