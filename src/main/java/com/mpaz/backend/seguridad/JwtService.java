package com.mpaz.backend.seguridad;

import com.mpaz.backend.modelo.Usuario;

import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class JwtService {

    private final JwtEncoder encoder;

    public JwtService(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    public String generarToken(Usuario usuario) {

        Instant ahora = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("mpaz-backend")
                .issuedAt(ahora)
                .expiresAt(ahora.plusSeconds(28800))
                .subject(usuario.usuario)
                .claim("rol", List.of(usuario.rol))
                .build();

        JwsHeader header =
                JwsHeader.with(MacAlgorithm.HS256).build();

        return encoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}