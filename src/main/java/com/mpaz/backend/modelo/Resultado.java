package com.mpaz.backend.modelo;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "resultados")
public class Resultado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    public String estudiante;

    public Long contenidoId;

    public String asignatura;

    public String objetivo;

    public String titulo;

    public String respuesta;

    public int correctas;

    public int incorrectas;

    public int rendimiento;

    public int intento;

    public String fortaleza;

    public String reforzar;

    public String estado = "PENDIENTE";

    public String docente;

    public LocalDateTime fecha;

    public Resultado() {
    }
}