package com.mpaz.backend.repositorio;

import com.mpaz.backend.modelo.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository
        extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsuario(String usuario);

    boolean existsByUsuario(String usuario);

 java.util.List<Usuario> findByRol(String rol);
}
