package com.mpaz.backend.repositorio;
import com.mpaz.backend.modelo.SolicitudCambio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface SolicitudCambioRepository extends JpaRepository<SolicitudCambio,Long> { List<SolicitudCambio> findAllByOrderByIdDesc(); boolean existsByTipoAndRecursoIdAndEstado(String tipo,Long recursoId,String estado); boolean existsByTipoAndPropuestaIdAndEstado(String tipo,Long propuestaId,String estado); }
