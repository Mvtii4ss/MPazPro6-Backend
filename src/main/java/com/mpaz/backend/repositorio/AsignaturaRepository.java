package com.mpaz.backend.repositorio;
import com.mpaz.backend.modelo.Asignatura;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface AsignaturaRepository extends JpaRepository<Asignatura,Long> { Optional<Asignatura> findByCodigo(String codigo); List<Asignatura> findByActivaTrueOrderByIdAsc(); }
