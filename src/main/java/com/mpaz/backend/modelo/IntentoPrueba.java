package com.mpaz.backend.modelo;

import jakarta.persistence.*;

@Entity
@Table(name="intentos_prueba", uniqueConstraints=@UniqueConstraint(columnNames={"prueba_id","estudiante","intento"}))
public class IntentoPrueba {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="prueba_id", nullable=false) public PruebaFinal prueba;
    @Column(nullable=false) public String estudiante;
    public int intento;
    public int correctas;
    public int incorrectas;
    public int rendimiento;
    @Column(nullable=false) public String estado = "PENDIENTE";
    public String docente;
    @Column(nullable=false) public java.time.LocalDateTime fecha;
}
