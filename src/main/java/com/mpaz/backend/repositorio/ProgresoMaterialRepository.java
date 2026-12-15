package com.mpaz.backend.repositorio;
import com.mpaz.backend.modelo.ProgresoMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ProgresoMaterialRepository extends JpaRepository<ProgresoMaterial,Long> { boolean existsByMaterial_IdAndEstudiante(Long id,String estudiante); }
