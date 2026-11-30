package com.mpaz.backend.repositorio;

import com.mpaz.backend.modelo.Resultado;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResultadoRepository
        extends JpaRepository<Resultado, Long> {

    List<Resultado> findByEstudiante(String estudiante);

    long countByEstudianteAndContenidoId(
            String estudiante,
            Long contenidoId
    );
}