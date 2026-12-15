package com.mpaz.backend.modelo;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="progreso_material",uniqueConstraints=@UniqueConstraint(columnNames={"material_id","estudiante"}))
public class ProgresoMaterial {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @ManyToOne(optional=false) @JoinColumn(name="material_id",nullable=false) public Material material;
 @Column(nullable=false) public String estudiante;
 public LocalDateTime fecha=LocalDateTime.now();
}
