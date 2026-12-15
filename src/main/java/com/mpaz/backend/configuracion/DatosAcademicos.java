package com.mpaz.backend.configuracion;
import com.mpaz.backend.modelo.*;
import com.mpaz.backend.repositorio.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.core.annotation.Order;
import java.util.*;
@Configuration public class DatosAcademicos {
 @Bean @Order(2) CommandLineRunner cargarAcademico(AsignaturaRepository a, UnidadRepository u, ContenidoRepository c, PruebaFinalRepository p){return args->{
 String[][] datos={{"MA06","Matemática","Números y operaciones","Resolver problemas con números naturales"},{"LE06","Lenguaje y Comunicación","Comprensión lectora","Comprender textos y realizar inferencias"},{"CN06","Ciencias Naturales","Seres vivos","Comprender procesos de los seres vivos"},{"HI06","Historia, Geografía y Ciencias Sociales","Formación ciudadana","Comprender la organización política de Chile"}};
 for(String[] d:datos){
 Asignatura as=a.findByCodigo(d[0]).orElseGet(()->{Asignatura x=new Asignatura();x.codigo=d[0];x.nombre=d[1];return a.save(x);});
 Unidad primera=u.findByAsignatura_IdOrderByNumeroAsc(as.id).stream().filter(x->x.numero==1).findFirst().orElseGet(()->{Unidad x=new Unidad();x.asignatura=as;x.numero=1;x.titulo=d[2];x.objetivo=d[3];x.estado="AUTORIZADO";x.creador="profesor1";x.revisor="utp1";return u.save(x);});
 for(Contenido x:c.findAll())if(x.unidad==null&&as.nombre.equals(x.asignatura)){x.unidad=primera;c.save(x);}
 for(PruebaFinal x:p.findAll())if(x.unidad==null&&as.nombre.equals(x.asignatura)){x.unidad=primera;p.save(x);}
 }
 };}
}
