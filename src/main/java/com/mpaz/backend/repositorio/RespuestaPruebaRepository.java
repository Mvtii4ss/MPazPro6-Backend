package com.mpaz.backend.repositorio;

import com.mpaz.backend.modelo.RespuestaPrueba;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface RespuestaPruebaRepository extends JpaRepository<RespuestaPrueba, Long> {
    List<RespuestaPrueba> findByIntento_IdOrderByPregunta_OrdenAsc(Long intentoId);
}
