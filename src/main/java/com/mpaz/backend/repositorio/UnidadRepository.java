package com.mpaz.backend.repositorio;
import com.mpaz.backend.modelo.Unidad;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface UnidadRepository extends JpaRepository<Unidad,Long> { List<Unidad> findByAsignatura_IdOrderByNumeroAsc(Long id); boolean existsByAsignatura_IdAndNumero(Long id,int numero); }
