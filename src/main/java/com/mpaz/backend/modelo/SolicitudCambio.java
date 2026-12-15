package com.mpaz.backend.modelo;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="solicitudes_cambio")
public class SolicitudCambio {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) @JoinColumn(name="unidad_id",nullable=false) public Unidad unidad;
 public String tipo; // UNIDAD, MATERIAL, ACTIVIDAD, PRUEBA
 public String accion; // EDITAR, ELIMINAR
 public Long recursoId;
 public Long propuestaId;
 public String titulo;
 @Column(length=2000) public String objetivo;
 @Column(length=5000) public String descripcion;
 public String estado="PENDIENTE";
 public String creador;
 public String revisor;
 @Column(length=2000) public String observaciones;
 public LocalDateTime fechaCreacion=LocalDateTime.now();
 public LocalDateTime fechaRevision;
 @Version public Long version;
}
