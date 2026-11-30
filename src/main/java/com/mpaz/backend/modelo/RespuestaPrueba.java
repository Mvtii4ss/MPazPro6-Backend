package com.mpaz.backend.modelo;

import jakarta.persistence.*;

@Entity
@Table(name="respuestas_prueba", uniqueConstraints=@UniqueConstraint(columnNames={"intento_id","pregunta_id"}))
public class RespuestaPrueba {
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="intento_id", nullable=false) public IntentoPrueba intento;
    @ManyToOne(optional=false, fetch=FetchType.LAZY)
    @JoinColumn(name="pregunta_id", nullable=false) public PreguntaPrueba pregunta;
    @Column(nullable=false,length=1) public String respuesta;
    public boolean correcta;
}
