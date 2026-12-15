package com.mpaz.backend.repositorio;

import com.mpaz.backend.modelo.PruebaFinal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface PruebaFinalRepository extends JpaRepository<PruebaFinal, Long> {
    List<PruebaFinal> findByEstado(String estado);
    List<PruebaFinal> findByEstadoAndAsignatura(String estado, String asignatura);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PruebaFinal p where p.id = :id")
    Optional<PruebaFinal> buscarParaActualizar(@Param("id") Long id);

    List<PruebaFinal> findByUnidad_IdOrderByIdAsc(Long id);
}
