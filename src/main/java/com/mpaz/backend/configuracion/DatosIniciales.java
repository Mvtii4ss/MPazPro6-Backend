package com.mpaz.backend.configuracion;

import com.mpaz.backend.modelo.Usuario;
import com.mpaz.backend.modelo.Contenido;
import com.mpaz.backend.repositorio.UsuarioRepository;
import com.mpaz.backend.repositorio.ContenidoRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DatosIniciales {

    @Bean
    @org.springframework.core.annotation.Order(1)
    public CommandLineRunner cargarDatos(
            UsuarioRepository usuarios,
            ContenidoRepository contenidos,
            PasswordEncoder encoder
    ) {

        return args -> {

            crearUsuario(
                    usuarios,
                    encoder,
                    "estudiante1",
                    "Alumno2026!",
                    "ESTUDIANTE"
            );

            crearUsuario(
                    usuarios,
                    encoder,
                    "profesor1",
                    "Profe2026!",
                    "DOCENTE"
            );

            crearUsuario(
                    usuarios,
                    encoder,
                    "utp1",
                    "Utp2026!",
                    "UTP"
            );

            if (contenidos.count() == 0) {

                contenidos.save(new Contenido(
                        "Matemática",
                        "MA06 OA 02",
                        "Multiplicación y división",
                        "La multiplicación permite sumar una cantidad repetidas veces. Por ejemplo, 8 x 7 = 56.",
                        "¿Cuánto es 8 × 7?",
                        "54",
                        "56",
                        "64",
                        "48",
                        "B",
                        "AUTORIZADO"
                ));

                contenidos.save(new Contenido(
                        "Lenguaje y Comunicación",
                        "LE06 OA 06",
                        "Comprensión lectora",
                        "Las inferencias permiten comprender información que no aparece directamente escrita en un texto.",
                        "María salió con paraguas porque el cielo estaba oscuro. ¿Qué podemos inferir?",
                        "Hacía mucho calor",
                        "María iba a dormir",
                        "Probablemente llovería",
                        "No había nubes",
                        "C",
                        "AUTORIZADO"
                ));

                contenidos.save(new Contenido(
                        "Ciencias Naturales",
                        "CN06 OA 01",
                        "La fotosíntesis",
                        "Las plantas utilizan luz solar, agua y dióxido de carbono para producir azúcares y liberar oxígeno.",
                        "¿Qué necesitan las plantas para realizar la fotosíntesis?",
                        "Luz solar, agua y dióxido de carbono",
                        "Solamente agua",
                        "Solamente oxígeno",
                        "Tierra y sal",
                        "A",
                        "AUTORIZADO"
                ));

                contenidos.save(new Contenido(
                        "Historia, Geografía y Ciencias Sociales",
                        "HI06 OA 15",
                        "Organización política de Chile",
                        "El Estado se organiza mediante distintos poderes, entre ellos el Ejecutivo, Legislativo y Judicial.",
                        "¿Qué poder del Estado participa en la elaboración de las leyes?",
                        "Poder Judicial",
                        "Poder Ejecutivo",
                        "Poder Municipal",
                        "Poder Legislativo",
                        "D",
                        "AUTORIZADO"
                ));
            }

            System.out.println(
                    "Datos iniciales MPAZ PRO 6 preparados."
            );
        };
    }

    private void crearUsuario(
            UsuarioRepository usuarios,
            PasswordEncoder encoder,
            String nombre,
            String clave,
            String rol
    ) {

        if (!usuarios.existsByUsuario(nombre)) {

            usuarios.save(new Usuario(
                    nombre,
                    encoder.encode(clave),
                    rol
            ));
        }
    }
}
