package com.mpaz.backend.controlador;

import com.mpaz.backend.modelo.Contenido;
import com.mpaz.backend.modelo.Resultado;
import com.mpaz.backend.repositorio.ContenidoRepository;
import com.mpaz.backend.repositorio.ResultadoRepository;

import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class ResultadoController {

    private final ResultadoRepository resultados;
    private final ContenidoRepository contenidos;

    public ResultadoController(
            ResultadoRepository resultados,
            ContenidoRepository contenidos
    ) {
        this.resultados = resultados;
        this.contenidos = contenidos;
    }

    public record Respuesta(
            Long contenidoId,
            String respuesta
    ) {}

    @PostMapping("/estudiante/actividades")
    public synchronized Map<String, Object> realizarActividad(
            @RequestBody Respuesta datos,
            Authentication auth
    ) {

        if (datos.contenidoId() == null ||
                datos.respuesta() == null ||
                !Set.of("A", "B", "C", "D")
                        .contains(datos.respuesta())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Respuesta inválida"
            );
        }

        Contenido contenido = contenidos
                .findById(datos.contenidoId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Contenido no encontrado"
                        )
                );

        if (!"AUTORIZADO".equals(contenido.estado)||contenido.unidad==null||!"AUTORIZADO".equals(contenido.unidad.estado)||!contenido.unidad.asignatura.activa) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Contenido no autorizado"
            );
        }

        String estudiante = auth.getName();

        long intentos = resultados
                .countByEstudianteAndContenidoId(
                        estudiante,
                        contenido.id
                );

        if (intentos >= contenido.maxIntentos) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Has alcanzado el máximo de intentos"
            );
        }

        boolean correcta = contenido.respuestaCorrecta
                .equals(datos.respuesta());

        Resultado resultado = new Resultado();

        resultado.estudiante = estudiante;
        resultado.contenidoId = contenido.id;
        resultado.asignatura = contenido.asignatura;
        resultado.objetivo = contenido.objetivo;
        resultado.titulo = contenido.titulo;
        resultado.respuesta = datos.respuesta();

        resultado.correctas = correcta ? 1 : 0;
        resultado.incorrectas = correcta ? 0 : 1;
        resultado.rendimiento = correcta ? 100 : 0;

        resultado.intento = (int) intentos + 1;

        resultado.fortaleza = correcta
                ? contenido.titulo
                : "Aún por demostrar";

        resultado.reforzar = correcta
                ? "Sin refuerzo en esta actividad"
                : contenido.titulo;

        resultado.estado = "PENDIENTE";
        resultado.fecha = LocalDateTime.now();

        resultados.save(resultado);

        return Map.of(
                "id", resultado.id,
                "correcta", correcta,
                "correctas", resultado.correctas,
                "incorrectas", resultado.incorrectas,
                "rendimiento", resultado.rendimiento,
                "intento", resultado.intento,
                "maxIntentos", contenido.maxIntentos
        );
    }

    public record ResultadoEstudiante(
            Long id,
            String asignatura,
            String titulo,
            int correctas,
            int incorrectas,
            int rendimiento,
            int intento
    ) {}

    @GetMapping("/estudiante/resultados")
    public List<ResultadoEstudiante> misResultados(
            Authentication auth
    ) {

        return resultados.findByEstudiante(auth.getName())
                .stream()
                .map(r -> new ResultadoEstudiante(
                        r.id,
                        r.asignatura,
                        r.titulo,
                        r.correctas,
                        r.incorrectas,
                        r.rendimiento,
                        r.intento
                ))
                .toList();
    }

    @GetMapping("/docente/informes")
    public List<Resultado> consultarInformes() {

        return resultados.findAll();
    }

    @PatchMapping("/docente/informes/{id}/validar")
    public Resultado validarInforme(
            @PathVariable Long id,
            Authentication auth
    ) {

        Resultado informe = buscarResultado(id);

        informe.estado = "VALIDADO";
        informe.docente = auth.getName();

        return resultados.save(informe);
    }

    @GetMapping("/docente/informes/{id}/descargar")
    public ResponseEntity<byte[]> descargarInforme(
            @PathVariable Long id
    ) {

        Resultado r = buscarResultado(id);

        String texto = """
                INFORME PEDAGÓGICO MPAZ PRO 6

                Estudiante: %s
                Curso: Sexto Básico
                Asignatura: %s
                Objetivo: %s
                Contenido: %s
                Respuestas correctas: %d
                Respuestas incorrectas: %d
                Rendimiento: %d%%
                Intento: %d
                Fortaleza: %s
                Contenido a reforzar: %s
                Fecha: %s
                Docente: %s
                Estado: %s

                Informe académico de demostración.
                No constituye un diagnóstico pedagógico.
                """.formatted(
                r.estudiante,
                r.asignatura,
                r.objetivo,
                r.titulo,
                r.correctas,
                r.incorrectas,
                r.rendimiento,
                r.intento,
                r.fortaleza,
                r.reforzar,
                r.fecha,
                r.docente == null
                        ? "Pendiente de validación"
                        : r.docente,
                r.estado
        );

        byte[] archivo = texto.getBytes(
                StandardCharsets.UTF_8
        );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=informe-" + id + ".txt"
                )
                .contentType(
                        MediaType.parseMediaType(
                                "text/plain;charset=UTF-8"
                        )
                )
                .body(archivo);
    }

    private Resultado buscarResultado(Long id) {

        return resultados.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Informe no encontrado"
                        )
                );
    }
}
