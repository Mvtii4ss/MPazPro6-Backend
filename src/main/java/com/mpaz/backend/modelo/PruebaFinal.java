package com.mpaz.backend.modelo;

import jakarta.persistence.*;

@Entity
@Table(name="pruebas_finales")
public class PruebaFinal {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @ManyToOne @JoinColumn(name="unidad_id") public Unidad unidad;
    public java.time.LocalDateTime fechaCreacion=java.time.LocalDateTime.now();

    @Column(nullable=false) public String asignatura;
    @Column(nullable=false) public String titulo;
    @Column(nullable=false, length=1000) public String objetivo;
    @Column(nullable=false) public String estado = "PENDIENTE";
    public int maxIntentos = 3;
    @Column(nullable=false) public String creador;
}
