package com.mpaz.backend.controlador;

import com.mpaz.backend.modelo.Contenido;
import com.mpaz.backend.repositorio.ContenidoRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class ContenidoController {

    private final ContenidoRepository contenidos;

    private static final Set<String> ASIGNATURAS = Set.of(
            "Matemática",
            "Lenguaje y Comunicación",
            "Ciencias Naturales",
            "Historia, Geografía y Ciencias Sociales"
    );

    public ContenidoController(
            ContenidoRepository contenidos
    ) {
        this.contenidos = contenidos;
    }

    public record NuevoContenido(
            String asignatura,
            String objetivo,
            String titulo,
            String descripcion,
            String pregunta,
            String alternativaA,
            String alternativaB,
            String alternativaC,
            String alternativaD,
            String respuestaCorrecta
    ) {}

    public record Intentos(
            Integer maxIntentos
    ) {}

    @GetMapping("/contenidos")
    public List<Contenido> listarContenidos(
            Authentication auth
    ) {

        boolean estudiante = auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority()
                        .equals("ROLE_ESTUDIANTE"));

        if (estudiante) {
            return contenidos.findByEstado("AUTORIZADO");
        }

        return contenidos.findAll();
    }

    @GetMapping("/contenidos/asignatura")
    public List<Contenido> porAsignatura(
            @RequestParam String asignatura,
            Authentication auth
    ) {

        boolean estudiante = auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority()
                        .equals("ROLE_ESTUDIANTE"));

        if (estudiante) {
            return contenidos.findByAsignaturaAndEstado(
                    asignatura,
                    "AUTORIZADO"
            );
        }

        return contenidos.findByAsignatura(asignatura);
    }

    @PostMapping("/docente/contenidos")
    @ResponseStatus(HttpStatus.CREATED)
    public Contenido crearContenido(
            @RequestBody NuevoContenido datos
    ) {

        if (datos.asignatura() == null ||
                !ASIGNATURAS.contains(datos.asignatura()) ||
                vacio(datos.objetivo()) ||
                vacio(datos.titulo()) ||
                vacio(datos.descripcion()) ||
                vacio(datos.pregunta()) ||
                vacio(datos.alternativaA()) ||
                vacio(datos.alternativaB()) ||
                vacio(datos.alternativaC()) ||
                vacio(datos.alternativaD()) ||
                vacio(datos.respuestaCorrecta())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Completa todos los campos"
            );
        }

        if (!Set.of("A", "B", "C", "D")
                .contains(datos.respuestaCorrecta())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "La respuesta correcta debe ser A, B, C o D"
            );
        }

        Contenido contenido = new Contenido(
                datos.asignatura(),
                datos.objetivo(),
                datos.titulo(),
                datos.descripcion(),
                datos.pregunta(),
                datos.alternativaA(),
                datos.alternativaB(),
                datos.alternativaC(),
                datos.alternativaD(),
                datos.respuestaCorrecta(),
                "PENDIENTE"
        );

        return contenidos.save(contenido);
    }

    @GetMapping("/utp/contenidos")
    public List<Contenido> pendientes() {

        return contenidos.findByEstado("PENDIENTE");
    }

    @PatchMapping("/utp/contenidos/{id}/autorizar")
    public Contenido autorizar(
            @PathVariable Long id
    ) {

        Contenido contenido = buscarContenido(id);

        contenido.estado = "AUTORIZADO";

        return contenidos.save(contenido);
    }

    @PutMapping("/docente/contenidos/{id}/intentos")
    public Contenido configurarIntentos(
            @PathVariable Long id,
            @RequestBody Intentos datos
    ) {

        if (datos.maxIntentos() == null ||
                datos.maxIntentos() < 1 ||
                datos.maxIntentos() > 20) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Los intentos deben estar entre 1 y 20"
            );
        }

        Contenido contenido = buscarContenido(id);

        contenido.maxIntentos = datos.maxIntentos();

        return contenidos.save(contenido);
    }

    @GetMapping("/utp/contenidos/{id}/revision")
    public Map<String, Object> revisarContenido(
            @PathVariable Long id
    ) {

        Contenido contenido = buscarContenido(id);

        return Map.of(
                "contenido", contenido,
                "respuestaCorrecta", contenido.respuestaCorrecta
        );
    }

    private Contenido buscarContenido(Long id) {

        return contenidos.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Contenido no encontrado"
                        )
                );
    }

    private boolean vacio(String texto) {
        return texto == null || texto.isBlank();
    }
}