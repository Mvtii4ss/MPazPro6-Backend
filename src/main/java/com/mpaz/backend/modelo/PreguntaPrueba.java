package com.mpaz.backend.modelo;

import jakarta.persistence.*;

@Entity
@Table(name="preguntas_prueba", uniqueConstraints=@UniqueConstraint(columnNames={"prueba_id","orden"}))
public class PreguntaPrueba {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="prueba_id", nullable=false) public PruebaFinal prueba;
    public int orden;
    @Column(nullable=false,length=1000) public String pregunta;
    @Column(nullable=false,length=1000) public String alternativaA;
    @Column(nullable=false,length=1000) public String alternativaB;
    @Column(nullable=false,length=1000) public String alternativaC;
    @Column(nullable=false,length=1000) public String alternativaD;
    @com.fasterxml.jackson.annotation.JsonIgnore
    @Column(nullable=false,length=1) public String respuestaCorrecta;
}
