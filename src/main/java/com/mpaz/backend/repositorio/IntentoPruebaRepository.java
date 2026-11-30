package com.mpaz.backend.repositorio;

import com.mpaz.backend.modelo.IntentoPrueba;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface IntentoPruebaRepository extends JpaRepository<IntentoPrueba, Long> {
    long countByPrueba_IdAndEstudiante(Long pruebaId, String estudiante);
    List<IntentoPrueba> findByEstudianteOrderByIdDesc(String estudiante);
    List<IntentoPrueba> findByPrueba_IdAndEstudianteOrderByIntentoDesc(Long pruebaId, String estudiante);
}
