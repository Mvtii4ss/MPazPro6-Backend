package com.mpaz.backend.modelo;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Table(name = "contenidos")
public class Contenido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;
    @ManyToOne @JoinColumn(name="unidad_id") public Unidad unidad;
    public java.time.LocalDateTime fechaCreacion=java.time.LocalDateTime.now();

    public String asignatura;

    public String objetivo;

    public String titulo;

    @Column(length = 5000)
    public String descripcion;

    @Column(length = 1000)
    public String pregunta;

    public String alternativaA;
    public String alternativaB;
    public String alternativaC;
    public String alternativaD;

    @JsonIgnore
    public String respuestaCorrecta;

    public String estado = "PENDIENTE";

    public int maxIntentos = 3;

    public Contenido() {
    }

    public Contenido(
            String asignatura,
            String objetivo,
            String titulo,
            String descripcion,
            String pregunta,
            String alternativaA,
            String alternativaB,
            String alternativaC,
            String alternativaD,
            String respuestaCorrecta,
            String estado
    ) {
        this.asignatura = asignatura;
        this.objetivo = objetivo;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.pregunta = pregunta;
        this.alternativaA = alternativaA;
        this.alternativaB = alternativaB;
        this.alternativaC = alternativaC;
        this.alternativaD = alternativaD;
        this.respuestaCorrecta = respuestaCorrecta;
        this.estado = estado;
    }
}
