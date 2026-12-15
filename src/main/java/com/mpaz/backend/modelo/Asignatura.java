package com.mpaz.backend.modelo;
import jakarta.persistence.*;
@Entity @Table(name="asignaturas")
public class Asignatura {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
 @Column(nullable=false,unique=true,length=20) public String codigo;
 @Column(nullable=false,unique=true,length=150) public String nombre;
 public boolean activa=true;
}
