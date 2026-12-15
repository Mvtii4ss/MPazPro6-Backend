package com.mpaz.backend.modelo;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="unidades",uniqueConstraints=@UniqueConstraint(columnNames={"asignatura_id","numero"}))
public class Unidad {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) @JoinColumn(name="asignatura_id",nullable=false) public Asignatura asignatura;
 public int numero;
 @Column(nullable=false,length=255) public String titulo;
 @Column(nullable=false,length=2000) public String objetivo;
 @Column(length=5000) public String descripcion;
 @Column(nullable=false) public String estado="PENDIENTE";
 public String creador;
 public String revisor;
 @Column(length=2000) public String observaciones;
 public LocalDateTime fechaCreacion=LocalDateTime.now();
 @Version public Long version;
}
