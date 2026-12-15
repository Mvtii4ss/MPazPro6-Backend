package com.mpaz.backend.controlador;

import com.mpaz.backend.modelo.*;
import com.mpaz.backend.repositorio.*;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import java.time.LocalDateTime;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api")
@Transactional
public class PruebaFinalController {
    private final PruebaFinalRepository pruebas; private final UnidadRepository unidades; private final SolicitudCambioRepository solicitudes;
    private final PreguntaPruebaRepository preguntas;
    private final IntentoPruebaRepository intentos;
    private final RespuestaPruebaRepository respuestas;
    private static final Set<String> LETRAS = Set.of("A","B","C","D");
    private static final Set<String> ASIGNATURAS = Set.of("Matemática","Lenguaje y Comunicación","Ciencias Naturales","Historia, Geografía y Ciencias Sociales");
    public PruebaFinalController(PruebaFinalRepository pruebas, PreguntaPruebaRepository preguntas, IntentoPruebaRepository intentos, RespuestaPruebaRepository respuestas, UnidadRepository unidades, SolicitudCambioRepository solicitudes) {
        this.unidades=unidades;this.solicitudes=solicitudes;this.pruebas=pruebas; this.preguntas=preguntas; this.intentos=intentos; this.respuestas=respuestas;
    }
    public record NuevaPregunta(String pregunta,String alternativaA,String alternativaB,String alternativaC,String alternativaD,String respuestaCorrecta) {}
    public record NuevaPrueba(String asignatura,String titulo,String objetivo,Integer maxIntentos,List<NuevaPregunta> preguntas,Long unidadId) {}
    public record Limite(Integer maxIntentos) {}
    public record Seleccion(Long preguntaId,String respuesta) {}
    public record Envio(List<Seleccion> respuestas) {}
    public record PreguntaVista(Long id,int orden,String pregunta,String alternativaA,String alternativaB,String alternativaC,String alternativaD,String respuestaCorrecta) {}
    public record PruebaVista(Long id,String asignatura,String titulo,String objetivo,String estado,int maxIntentos,String creador,int cantidadPreguntas,long intentosUtilizados,Long unidadId) {}
    public record Detalle(PruebaVista prueba,List<PreguntaVista> preguntas) {}
    public record RespuestaVista(Long preguntaId,int orden,String pregunta,String alternativaA,String alternativaB,String alternativaC,String alternativaD,String respuesta,boolean correcta,String respuestaCorrecta) {}
    public record IntentoVista(Long id,Long pruebaId,String estudiante,String asignatura,String titulo,String objetivo,int intento,int correctas,int incorrectas,int rendimiento,String estado,String docente,LocalDateTime fecha,int maxIntentos,String fortaleza,String reforzar) {}
    public record DetalleIntento(IntentoVista intento,List<RespuestaVista> respuestas) {}
    private static ResponseStatusException error(HttpStatus status,String mensaje){return new ResponseStatusException(status,mensaje);}
    private static boolean texto(String s,int max){return s!=null&&!s.isBlank()&&s.length()<=max;}
    private static boolean letra(String s){return s!=null&&LETRAS.contains(s);}
    private static void limite(Integer n){if(n==null||n<1||n>20)throw error(HttpStatus.BAD_REQUEST,"Intentos entre 1 y 20");}
    private PruebaFinal buscar(Long id){return pruebas.findById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Prueba no encontrada"));}
    private PruebaFinal bloquear(Long id){return pruebas.buscarParaActualizar(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Prueba no encontrada"));}
    private void autorizada(PruebaFinal p){if(!"AUTORIZADO".equals(p.estado)||p.unidad==null||!"AUTORIZADO".equals(p.unidad.estado)||!p.unidad.asignatura.activa)throw error(HttpStatus.FORBIDDEN,"Prueba no autorizada");}
    private PruebaVista vista(PruebaFinal p,String estudiante){return new PruebaVista(p.id,p.asignatura,p.titulo,p.objetivo,p.estado,p.maxIntentos,p.creador,preguntas.findByPrueba_IdOrderByOrdenAsc(p.id).size(),estudiante==null?0:intentos.countByPrueba_IdAndEstudiante(p.id,estudiante),p.unidad==null?null:p.unidad.id);}
    private Detalle detalle(PruebaFinal p,String estudiante,boolean clave){return new Detalle(vista(p,estudiante),preguntas.findByPrueba_IdOrderByOrdenAsc(p.id).stream().map(q->new PreguntaVista(q.id,q.orden,q.pregunta,q.alternativaA,q.alternativaB,q.alternativaC,q.alternativaD,clave?q.respuestaCorrecta:null)).toList());}
    @PostMapping("/docente/pruebas") @ResponseStatus(HttpStatus.CREATED)
    public Detalle crear(@RequestBody NuevaPrueba d,Authentication auth){
        if(d==null||d.unidadId()==null||!texto(d.titulo(),255)||!texto(d.objetivo(),1000)||d.preguntas()==null||d.preguntas().size()<2||d.preguntas().size()>30)throw error(HttpStatus.BAD_REQUEST,"Datos inválidos: se requieren 2 a 30 preguntas");
        limite(d.maxIntentos());
        for(NuevaPregunta q:d.preguntas())if(q==null||!texto(q.pregunta(),1000)||!texto(q.alternativaA(),1000)||!texto(q.alternativaB(),1000)||!texto(q.alternativaC(),1000)||!texto(q.alternativaD(),1000)||!letra(q.respuestaCorrecta()))throw error(HttpStatus.BAD_REQUEST,"Pregunta inválida");
        Unidad u=unidades.findById(d.unidadId()).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Unidad no encontrada"));if(!"AUTORIZADO".equals(u.estado)||!u.asignatura.activa||(d.asignatura()!=null&&!u.asignatura.nombre.equals(d.asignatura())))throw error(HttpStatus.CONFLICT,"Unidad no autorizada o asignatura incompatible"); PruebaFinal p=new PruebaFinal();p.unidad=u;p.asignatura=u.asignatura.nombre;p.titulo=d.titulo().trim();p.objetivo=d.objetivo().trim();p.maxIntentos=d.maxIntentos();p.creador=auth.getName();pruebas.save(p);
        int orden=0;for(NuevaPregunta q:d.preguntas()){PreguntaPrueba x=new PreguntaPrueba();x.prueba=p;x.orden=++orden;x.pregunta=q.pregunta();x.alternativaA=q.alternativaA();x.alternativaB=q.alternativaB();x.alternativaC=q.alternativaC();x.alternativaD=q.alternativaD();x.respuestaCorrecta=q.respuestaCorrecta();preguntas.save(x);}return detalle(p,null,true);
    }
    @GetMapping({"/docente/pruebas","/utp/pruebas"}) public List<PruebaVista> listar(){return pruebas.findAll().stream().map(p->vista(p,null)).toList();}
    @GetMapping({"/docente/pruebas/{id}","/utp/pruebas/{id}"}) public Detalle revisar(@PathVariable Long id){return detalle(buscar(id),null,true);}
    @PutMapping("/docente/pruebas/{id}/intentos") public PruebaVista configurar(@PathVariable Long id,@RequestBody Limite d){limite(d.maxIntentos());PruebaFinal p=bloquear(id);p.maxIntentos=d.maxIntentos();return vista(p,null);}
    @PatchMapping("/utp/pruebas/{id}/autorizar") public PruebaVista autorizar(@PathVariable Long id){PruebaFinal p=bloquear(id);if(!"PENDIENTE".equals(p.estado)||p.unidad==null||!"AUTORIZADO".equals(p.unidad.estado)||!p.unidad.asignatura.activa||solicitudes.existsByTipoAndPropuestaIdAndEstado("PRUEBA",id,"PENDIENTE"))throw error(HttpStatus.CONFLICT,"No se puede autorizar directamente");p.estado="AUTORIZADO";return vista(p,null);}
    @GetMapping("/estudiante/pruebas") public List<PruebaVista> disponibles(@RequestParam(required=false) String asignatura,Authentication auth){return (asignatura==null?pruebas.findByEstado("AUTORIZADO"):pruebas.findByEstadoAndAsignatura("AUTORIZADO",asignatura)).stream().filter(p->p.unidad!=null&&"AUTORIZADO".equals(p.unidad.estado)&&p.unidad.asignatura.activa).map(p->vista(p,auth.getName())).toList();}
    @GetMapping("/estudiante/pruebas/{id}") public Detalle ver(@PathVariable Long id,Authentication auth){PruebaFinal p=buscar(id);autorizada(p);return detalle(p,auth.getName(),false);}
    @PostMapping("/estudiante/pruebas/{id}/intentos") @ResponseStatus(HttpStatus.CREATED)
    public DetalleIntento enviar(@PathVariable Long id,@RequestBody Envio d,Authentication auth){
        PruebaFinal p=bloquear(id);autorizada(p);String estudiante=auth.getName();long usados=intentos.countByPrueba_IdAndEstudiante(id,estudiante);if(usados>=p.maxIntentos)throw error(HttpStatus.CONFLICT,"Máximo de intentos alcanzado");
        List<PreguntaPrueba> qs=preguntas.findByPrueba_IdOrderByOrdenAsc(id);if(d==null||d.respuestas()==null||d.respuestas().size()!=qs.size())throw error(HttpStatus.BAD_REQUEST,"Responde todas las preguntas");
        Map<Long,String> mapa=new HashMap<>();for(Seleccion s:d.respuestas()){if(s==null||s.preguntaId()==null||!letra(s.respuesta())||mapa.putIfAbsent(s.preguntaId(),s.respuesta())!=null)throw error(HttpStatus.BAD_REQUEST,"Respuesta inválida o duplicada");}
        for(PreguntaPrueba q:qs)if(!mapa.containsKey(q.id))throw error(HttpStatus.BAD_REQUEST,"Pregunta ajena o faltante");
        IntentoPrueba i=new IntentoPrueba();i.prueba=p;i.estudiante=estudiante;i.intento=(int)usados+1;i.fecha=LocalDateTime.now();i.correctas=(int)qs.stream().filter(q->q.respuestaCorrecta.equals(mapa.get(q.id))).count();i.incorrectas=qs.size()-i.correctas;i.rendimiento=(int)Math.round(100.0*i.correctas/qs.size());intentos.save(i);
        for(PreguntaPrueba q:qs){RespuestaPrueba r=new RespuestaPrueba();r.intento=i;r.pregunta=q;r.respuesta=mapa.get(q.id);r.correcta=q.respuestaCorrecta.equals(r.respuesta);respuestas.save(r);}return detalleIntento(i,false);
    }
    private IntentoPrueba intento(Long id){return intentos.findById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Intento no encontrado"));}
    private IntentoVista resumen(IntentoPrueba i){PruebaFinal p=org.hibernate.Hibernate.unproxy(i.prueba, PruebaFinal.class);return new IntentoVista(i.id,p.id,i.estudiante,p.asignatura,p.titulo,p.objetivo,i.intento,i.correctas,i.incorrectas,i.rendimiento,i.estado,i.docente,i.fecha,p.maxIntentos,i.correctas>0?"Aciertos: "+i.correctas:"Aún por demostrar",i.incorrectas>0?"Repasar preguntas incorrectas: "+i.incorrectas:"Sin errores en este intento");}
    private DetalleIntento detalleIntento(IntentoPrueba i,boolean docente){return new DetalleIntento(resumen(i),respuestas.findByIntento_IdOrderByPregunta_OrdenAsc(i.id).stream().map(r->{PreguntaPrueba q=org.hibernate.Hibernate.unproxy(r.pregunta, PreguntaPrueba.class);return new RespuestaVista(q.id,q.orden,q.pregunta,q.alternativaA,q.alternativaB,q.alternativaC,q.alternativaD,r.respuesta,r.correcta,docente?q.respuestaCorrecta:null);}).toList());}
    @GetMapping("/estudiante/pruebas/resultados") public List<IntentoVista> misResultados(Authentication auth){return intentos.findByEstudianteOrderByIdDesc(auth.getName()).stream().map(this::resumen).toList();}
    @GetMapping("/estudiante/pruebas/resultados/{id}") public DetalleIntento miResultado(@PathVariable Long id,Authentication auth){IntentoPrueba i=intento(id);if(!i.estudiante.equals(auth.getName()))throw error(HttpStatus.FORBIDDEN,"Resultado ajeno");return detalleIntento(i,false);}
    @GetMapping("/docente/pruebas/informes") public List<IntentoVista> informes(){return intentos.findAll().stream().map(this::resumen).toList();}
    @GetMapping("/docente/pruebas/informes/{id}") public DetalleIntento informe(@PathVariable Long id){return detalleIntento(intento(id),true);}
    @PatchMapping("/docente/pruebas/informes/{id}/validar") public IntentoVista validar(@PathVariable Long id,Authentication auth){IntentoPrueba i=intento(id);i.estado="VALIDADO";i.docente=auth.getName();return resumen(i);}
    @GetMapping("/docente/pruebas/informes/{id}/descargar") public ResponseEntity<byte[]> descargar(@PathVariable Long id){IntentoPrueba i=intento(id);if(!"VALIDADO".equals(i.estado))throw error(HttpStatus.CONFLICT,"Valida primero el informe");DetalleIntento d=detalleIntento(i,true);IntentoVista v=d.intento();StringBuilder t=new StringBuilder("INFORME PEDAGÓGICO - PRUEBA FINAL\n");t.append("Estudiante: ").append(v.estudiante()).append("\nAsignatura: ").append(v.asignatura()).append("\nPrueba: ").append(v.titulo()).append("\nObjetivo: ").append(v.objetivo()).append("\nIntento: ").append(v.intento()).append("\nCorrectas: ").append(v.correctas()).append("\nIncorrectas: ").append(v.incorrectas()).append("\nRendimiento: ").append(v.rendimiento()).append("%\nFortaleza: ").append(v.fortaleza()).append("\nRefuerzo: ").append(v.reforzar()).append("\nDocente: ").append(v.docente()).append("\nFecha: ").append(v.fecha()).append("\nEstado: ").append(v.estado()).append('\n');for(RespuestaVista r:d.respuestas())t.append("\n").append(r.orden()).append(". ").append(r.pregunta()).append("\nRespuesta: ").append(r.respuesta()).append(" / Correcta: ").append(r.respuestaCorrecta()).append('\n');return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=prueba-informe-"+id+".txt").contentType(MediaType.parseMediaType("text/plain;charset=UTF-8")).body(t.toString().getBytes(StandardCharsets.UTF_8));}
}
