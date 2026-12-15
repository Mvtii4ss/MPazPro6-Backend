package com.mpaz.backend.repositorio;

import com.mpaz.backend.modelo.Contenido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ContenidoRepository
        extends JpaRepository<Contenido, Long> {

    List<Contenido> findByEstado(String estado);

    List<Contenido> findByAsignatura(String asignatura);

    List<Contenido> findByAsignaturaAndEstado(
            String asignatura,
            String estado
    );

    List<Contenido> findByUnidad_IdOrderByIdAsc(Long id);
}
