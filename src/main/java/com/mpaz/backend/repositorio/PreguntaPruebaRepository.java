package com.mpaz.backend.repositorio;

import com.mpaz.backend.modelo.PreguntaPrueba;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface PreguntaPruebaRepository extends JpaRepository<PreguntaPrueba, Long> {
    List<PreguntaPrueba> findByPrueba_IdOrderByOrdenAsc(Long pruebaId);
}
