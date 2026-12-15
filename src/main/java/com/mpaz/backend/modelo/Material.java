package com.mpaz.backend.modelo;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;
@Entity @Table(name="materiales")
public class Material {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) @JoinColumn(name="unidad_id",nullable=false) public Unidad unidad;
 @Column(nullable=false,length=255) public String titulo;
 @Column(length=5000) public String descripcion;
 public String nombreArchivo;
 public String tipoArchivo;
 @JsonIgnore @Lob @Column(columnDefinition="LONGBLOB") public byte[] archivo;
 public String estado="PENDIENTE";
 public String creador;
 public LocalDateTime fechaCreacion=LocalDateTime.now();
}
