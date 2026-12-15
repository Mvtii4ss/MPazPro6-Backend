package com.mpaz.backend.repositorio;
import com.mpaz.backend.modelo.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface MaterialRepository extends JpaRepository<Material,Long> { List<Material> findByUnidad_IdOrderByIdAsc(Long id); }
