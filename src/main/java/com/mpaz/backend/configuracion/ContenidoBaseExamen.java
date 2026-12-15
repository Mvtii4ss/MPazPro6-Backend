package com.mpaz.backend.configuracion;

import com.mpaz.backend.modelo.*;
import com.mpaz.backend.repositorio.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Configuration
public class ContenidoBaseExamen {
    private record Guia(String titulo, String descripcion, String ruta, String archivo) {}
    private record Pregunta(String texto, String a, String b, String c, String d, String correcta) {}
    private static class Bloque {
        String codigo, titulo, objetivo;
        int numero;
        List<Guia> guias = new ArrayList<>();
        List<Pregunta> preguntas = new ArrayList<>();
    }
    @Bean @Order(3)
    CommandLineRunner cargarContenidoBaseExamen(AsignaturaRepository asignaturas,
            UnidadRepository unidades, MaterialRepository materiales, ContenidoRepository contenidos,
            PruebaFinalRepository pruebas, PreguntaPruebaRepository preguntas,
            PlatformTransactionManager gestor) {
        return args -> {
            // Carga explícita únicamente cuando se solicita desde PowerShell.
            if (!"true".equalsIgnoreCase(System.getenv("MPAZ_CARGAR_BASE"))) return;
            List<Bloque> bloques = leer();
            TransactionTemplate tx = new TransactionTemplate(gestor);
            for (Bloque b : bloques) tx.executeWithoutResult(status -> {
                Asignatura as = asignaturas.findByCodigo(b.codigo).orElseThrow();
                Unidad u = unidades.findByAsignatura_IdOrderByNumeroAsc(as.id).stream()
                        .filter(x -> x.numero == b.numero).findFirst().orElse(null);
                if (u == null) {
                    u = new Unidad(); u.asignatura = as; u.numero = b.numero;
                    u.titulo = b.titulo; u.objetivo = b.objetivo; u.descripcion = "Contenido inicial de demostración.";
                    u.estado = "AUTORIZADO"; u.creador = "profesor1";
                    u = unidades.save(u);
                } else if (!"AUTORIZADO".equals(u.estado) || !b.titulo.equalsIgnoreCase(u.titulo)) {
                    System.out.println("MPAZ base: se conserva unidad existente " + b.codigo + " / " + b.numero);
                    return;
                }
                // No modifica recursos existentes; incluye archivados al comprobar duplicados.
                for (Guia g : b.guias) {
                    if (materiales.findByUnidad_IdOrderByIdAsc(u.id).stream().anyMatch(x -> g.titulo.equals(x.titulo))) continue;
                    Material m = new Material(); m.unidad = u; m.titulo = g.titulo;
                    m.descripcion = g.descripcion; m.nombreArchivo = g.archivo;
                    m.tipoArchivo = "application/pdf"; m.estado = "AUTORIZADO"; m.creador = "profesor1";
                    try (InputStream in = new ClassPathResource("contenido-base/" + g.ruta).getInputStream()) {
                        m.archivo = in.readAllBytes();
                    } catch (IOException e) { throw new UncheckedIOException(e); }
                    materiales.save(m);
                }
                for (int i = 0; i < 2; i++) {
                    Pregunta q = b.preguntas.get(i);
                    String titulo = "Actividad base " + (i+1) + " - " + b.titulo;
                    if (contenidos.findByUnidad_IdOrderByIdAsc(u.id).stream().anyMatch(x -> titulo.equals(x.titulo))) continue;
                    Contenido c = new Contenido(as.nombre,b.objetivo,titulo,"Revisa las guías de la unidad y responde.",q.texto,q.a,q.b,q.c,q.d,q.correcta,"AUTORIZADO");
                    c.unidad = u; contenidos.save(c);
                }
                String titulo = "Evaluación base - " + b.titulo;
                if (pruebas.findByUnidad_IdOrderByIdAsc(u.id).stream().noneMatch(x -> titulo.equals(x.titulo))) {
                    PruebaFinal p = new PruebaFinal(); p.unidad = u; p.asignatura = as.nombre;
                    p.titulo = titulo; p.objetivo = b.objetivo; p.estado = "AUTORIZADO"; p.creador = "profesor1";
                    pruebas.save(p);
                    int orden = 0;
                    for (Pregunta q : b.preguntas) {
                        PreguntaPrueba x = new PreguntaPrueba(); x.prueba = p; x.orden = ++orden;
                        x.pregunta = q.texto; x.alternativaA = q.a; x.alternativaB = q.b;
                        x.alternativaC = q.c; x.alternativaD = q.d; x.respuestaCorrecta = q.correcta;
                        preguntas.save(x);
                    }
                }
            });
            System.out.println("Contenido base MPAZ: carga finalizada.");
        };
    }
    private List<Bloque> leer() throws IOException {
        List<Bloque> lista = new ArrayList<>(); Bloque b = null;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new ClassPathResource("contenido-base/catalogo.tsv").getInputStream(), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = r.readLine()) != null) {
                if (linea.isBlank()) continue;
                String[] f = linea.split("\\t", -1);
                switch(f[0]) {
                    case "U" -> { b = new Bloque(); b.codigo=f[1]; b.numero=Integer.parseInt(f[2]); b.titulo=f[3]; b.objetivo=f[4]; lista.add(b); }
                    case "M" -> b.guias.add(new Guia(f[1],f[2],f[3],f[4]));
                    case "Q" -> b.preguntas.add(new Pregunta(f[1],f[2],f[3],f[4],f[5],f[6]));
                    default -> throw new IOException("Fila de catálogo desconocida");
                }
            }
        }
        return lista;
    }
}
