package com.salesianostriana.dam.opify.config;

import java.time.LocalDateTime;
import java.util.Set;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.salesianostriana.dam.opify.model.ColorEtiqueta;
import com.salesianostriana.dam.opify.model.EstadoRealizacion;
import com.salesianostriana.dam.opify.model.Etiqueta;
import com.salesianostriana.dam.opify.model.Favorito;
import com.salesianostriana.dam.opify.model.Opcion;
import com.salesianostriana.dam.opify.model.PenalizacionFallo;
import com.salesianostriana.dam.opify.model.Pregunta;
import com.salesianostriana.dam.opify.model.Realizacion;
import com.salesianostriana.dam.opify.model.RespuestaUsuario;
import com.salesianostriana.dam.opify.model.Rol;
import com.salesianostriana.dam.opify.model.Tema;
import com.salesianostriana.dam.opify.model.Test;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.repository.EtiquetaRepository;
import com.salesianostriana.dam.opify.repository.FavoritoRepository;
import com.salesianostriana.dam.opify.repository.PreguntaRepository;
import com.salesianostriana.dam.opify.repository.RealizacionRepository;
import com.salesianostriana.dam.opify.repository.TestRepository;
import com.salesianostriana.dam.opify.repository.UsuarioRepository;

import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Datos de prueba. SOLO se ejecuta con el perfil "dev" (la BD es H2 en memoria,
 * así que se vuelve a cargar en cada arranque). En "prod" no existe este bean.
 *
 * Lo hacemos en Java en vez de en data.sql para que las contraseñas se cifren con
 * el mismo PasswordEncoder que usa la app y para que las relaciones se monten
 * con los métodos helper de las entidades.
 *
 * Usuarios: admin / admin1234 (ADMIN), user / user1234 (USER), lucia / lucia1234 (USER)
 */
@Slf4j
@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataSeed implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final EtiquetaRepository etiquetaRepository;
    private final PreguntaRepository preguntaRepository;
    private final TestRepository testRepository;
    private final RealizacionRepository realizacionRepository;
    private final FavoritoRepository favoritoRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityManager entityManager;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        // ---------- Usuarios ----------
        Usuario admin = usuarioRepository.save(Usuario.builder()
                .nombre("Ana").apellidos("Admin").username("admin").email("admin@opify.dam")
                .password(passwordEncoder.encode("admin1234")).rol(Rol.ADMIN).build());
        Usuario user = usuarioRepository.save(Usuario.builder()
                .nombre("Pablo").apellidos("Opositor").username("user").email("user@opify.dam")
                .password(passwordEncoder.encode("user1234")).build());
        Usuario lucia = usuarioRepository.save(Usuario.builder()
                .nombre("Lucía").apellidos("García").username("lucia").email("lucia@opify.dam")
                .password(passwordEncoder.encode("lucia1234")).build());

        // ---------- Etiquetas ----------
        Etiqueta facil = etiqueta("Fácil", ColorEtiqueta.VERDE);
        Etiqueta medio = etiqueta("Medio", ColorEtiqueta.NARANJA);
        Etiqueta dificil = etiqueta("Difícil", ColorEtiqueta.ROJO);
        Etiqueta simulacro = etiqueta("Simulacro", ColorEtiqueta.AZUL);
        Etiqueta constitucion = etiqueta("Constitución", ColorEtiqueta.TURQUESA);
        Etiqueta estatuto = etiqueta("Estatuto de Andalucía", ColorEtiqueta.GRIS);

        // ---------- Banco de preguntas ----------
        Pregunta p1 = pregunta(Tema.TEMA_1, "¿En qué año se aprobó la Constitución Española vigente?",
                "Fue ratificada en referéndum el 6 de diciembre de 1978.",
                "1976", false, "1977", false, "1978", true, "1981", false);
        Pregunta p2 = pregunta(Tema.TEMA_1, "¿Cuántos artículos tiene la Constitución Española?",
                "169 artículos, además de disposiciones adicionales, transitorias, derogatoria y final.",
                "159", false, "169", true, "179", false, "189", false);
        Pregunta p3 = pregunta(Tema.TEMA_1, "¿Qué título de la Constitución Española regula la Corona?",
                "El Título II (arts. 56 a 65).",
                "Título Preliminar", false, "Título I", false, "Título II", true, "Título III", false);
        Pregunta p4 = pregunta(Tema.TEMA_1, "¿Qué artículo de la Constitución reconoce el derecho a la educación?",
                null,
                "Artículo 14", false, "Artículo 20", false, "Artículo 27", true, "Artículo 33", false);
        Pregunta p5 = pregunta(Tema.TEMA_3, "¿En qué año se aprobó el Estatuto de Autonomía de Andalucía vigente?",
                "Ley Orgánica 2/2007, de 19 de marzo.",
                "1981", false, "1997", false, "2007", true, "2011", false);
        Pregunta p6 = pregunta(Tema.TEMA_3, "¿Cuántas provincias tiene Andalucía?",
                null,
                "6", false, "7", false, "8", true, "9", false);
        Pregunta p7 = pregunta(Tema.TEMA_4, "Señala las instituciones que forman parte de la Junta de Andalucía:",
                "La Junta la integran el Parlamento, la Presidencia y el Consejo de Gobierno (art. 99 EAA).",
                "El Parlamento de Andalucía", true, "La Presidencia de la Junta", true,
                "El Consejo de Gobierno", true, "El Tribunal Superior de Justicia", false);
        Pregunta p8 = pregunta(Tema.TEMA_4, "¿Dónde tiene su sede el Parlamento de Andalucía?",
                null,
                "Granada", false, "Sevilla", true, "Córdoba", false, "Málaga", false);

        // ---------- Tests ----------
        Test t1 = Test.builder()
                .nombre("Constitución Española · básico")
                .descripcion("Preguntas generales sobre la Constitución de 1978.")
                .tiempoLimiteMin(10)
                .penalizacionFallo(PenalizacionFallo.UN_TERCIO)
                .publicado(true)
                .creadoPor(admin)
                .build();
        t1.addEtiqueta(facil);
        t1.addEtiqueta(constitucion);
        t1.addPregunta(p1, 1);
        t1.addPregunta(p2, 1);
        t1.addPregunta(p3, 1);
        t1.addPregunta(p4, 1);
        testRepository.save(t1);

        Test t2 = Test.builder()
                .nombre("Estatuto de Autonomía de Andalucía")
                .descripcion("Instituciones y organización territorial de Andalucía.")
                .penalizacionFallo(PenalizacionFallo.NINGUNA)
                .publicado(true)
                .creadoPor(admin)
                .build();
        t2.addEtiqueta(medio);
        t2.addEtiqueta(estatuto);
        t2.addPregunta(p5, 1);
        t2.addPregunta(p6, 1);
        t2.addPregunta(p7, 2); // la múltiple vale doble en este test
        t2.addPregunta(p8, 1);
        testRepository.save(t2);

        Test t3 = Test.builder()
                .nombre("Simulacro general (borrador)")
                .descripcion("Mezcla de Constitución y Estatuto. Aún sin publicar: un USER no lo ve.")
                .tiempoLimiteMin(30)
                .penalizacionFallo(PenalizacionFallo.UN_CUARTO)
                .publicado(false)
                .creadoPor(admin)
                .build();
        t3.addEtiqueta(dificil);
        t3.addEtiqueta(simulacro);
        // ¡La misma pregunta en varios tests! Por eso la puntuación vive en TestPregunta.
        t3.addPregunta(p1, 0.5);
        t3.addPregunta(p3, 0.5);
        t3.addPregunta(p5, 0.5);
        t3.addPregunta(p7, 1);
        testRepository.save(t3);

        // ---------- Una realización finalizada de "user" sobre t1 ----------
        // p1 bien (+1), p2 bien (+1), p3 mal (-1/3), p4 en blanco (0) => 1,67 / 4 => nota 4,17
        Realizacion r = Realizacion.builder()
                .usuario(user)
                .test(t1)
                .fechaInicio(LocalDateTime.now().minusDays(1))
                .fechaFin(LocalDateTime.now().minusDays(1).plusMinutes(6))
                .estado(EstadoRealizacion.FINALIZADA)
                .puntuacionObtenida(5.0 / 3)
                .puntuacionMaxima(4)
                .nota(Math.round((5.0 / 3) / 4 * 10 * 100) / 100.0)
                .aciertos(2).fallos(1).enBlanco(1)
                .build();
        r.addRespuesta(respuestaUsuario(p1, Set.of(correcta(p1)), true, 1));
        r.addRespuesta(respuestaUsuario(p2, Set.of(correcta(p2)), true, 1));
        r.addRespuesta(respuestaUsuario(p3, Set.of(p3.getOpciones().getFirst()), false, -1.0 / 3));
        r.addRespuesta(respuestaUsuario(p4, Set.of(), false, 0));
        realizacionRepository.save(r);

        // ---------- HU-08 (Javi): historial largo de "user" para probar las estadísticas ----------
        // 14 realizaciones finalizadas alternando t1 y t2, de hace 28 a hace 2 días, con la nota subiendo,
        // y 3 más de hace 38 a 58 días (el "mes anterior" para el «+X vs. mes anterior» de U8).
        // Sin respuestas guardadas: sirven para las gráficas, no para la corrección (U5).
        realizacionFinalizada(user, t1, 58, 3.0, 1, 2, 1);
        realizacionFinalizada(user, t2, 48, 3.5, 1, 2, 1);
        realizacionFinalizada(user, t1, 38, 4.0, 2, 1, 1);
        realizacionFinalizada(user, t1, 28, 2.5, 1, 2, 1);
        realizacionFinalizada(user, t2, 26, 3.0, 1, 2, 1);
        realizacionFinalizada(user, t1, 24, 3.5, 2, 2, 0);
        realizacionFinalizada(user, t2, 22, 4.0, 2, 1, 1);
        realizacionFinalizada(user, t1, 20, 4.5, 2, 1, 1);
        realizacionFinalizada(user, t2, 18, 5.0, 2, 1, 1);
        realizacionFinalizada(user, t1, 16, 5.5, 3, 1, 0);
        realizacionFinalizada(user, t2, 14, 6.0, 3, 1, 0);
        realizacionFinalizada(user, t1, 12, 6.5, 3, 0, 1);
        realizacionFinalizada(user, t2, 10, 7.0, 3, 1, 0);
        realizacionFinalizada(user, t1, 8, 7.5, 3, 0, 1);
        realizacionFinalizada(user, t2, 6, 8.0, 3, 0, 1);
        realizacionFinalizada(user, t1, 4, 8.5, 4, 0, 0);
        realizacionFinalizada(user, t2, 2, 9.0, 4, 0, 0);

        // ---------- Favoritos ----------
        favoritoRepository.save(Favorito.builder().usuario(user).test(t2).build());
        favoritoRepository.save(Favorito.builder().usuario(lucia).test(t1).build());

        // ---------- HU-07 (Javi): más realizaciones para probar el historial ----------
        // Sin respuestas guardadas: sirven para los listados (U6, A12), no para la corrección (U5).
        // Con ellas "user" tiene 3 (una en curso) y "lucia" 2, y hay varios tests y fechas distintas.
        realizacionSinRespuestas(user, t2, EstadoRealizacion.FINALIZADA, 3, 7.5, 3, 1, 0);
        realizacionSinRespuestas(user, t1, EstadoRealizacion.EN_CURSO, 0, 0, 0, 0, 0);
        realizacionSinRespuestas(lucia, t1, EstadoRealizacion.FINALIZADA, 2, 10, 4, 0, 0);
        realizacionSinRespuestas(lucia, t2, EstadoRealizacion.FINALIZADA, 5, 5, 2, 1, 1);

        // ---------- #37 (David): búsqueda avanzada del banco de preguntas ----------
        // Etiquetas de las preguntas y 3 preguntas huérfanas (en ningún test) para probar cada filtro:
        //  - tema: TEMA_1 tiene 4 (p1-p4); TEMA_10 solo p11 (para ver que el orden por tema va por número).
        //  - tipo: múltiples p7 y p10; el resto, únicas.
        //  - estado/minUsos: p1, p3, p5 y p7 están en 2 tests; p9, p10 y p11, en ninguno.
        //  - fechas: p1-p4 hace 60 días, p5-p6 hace 15, p7-p8 hace 5 y p9-p11 hoy (al final del método).
        etiquetar(p1, constitucion, facil);
        etiquetar(p2, constitucion, facil);
        etiquetar(p3, constitucion, medio);
        etiquetar(p4, constitucion);
        etiquetar(p5, estatuto, facil);
        etiquetar(p6, estatuto, facil);
        etiquetar(p7, estatuto, dificil);
        etiquetar(p8, estatuto);
        Pregunta p9 = pregunta(Tema.TEMA_8,
                "Si la norma del procedimiento no fija un plazo, ¿cuál es el plazo máximo para resolver y notificar?",
                "Artículo 21.3 de la Ley 39/2015: tres meses.",
                "Un mes", false, "Tres meses", true, "Seis meses", false, "Un año", false);
        etiquetar(p9, medio);
        Pregunta p10 = pregunta(Tema.TEMA_6,
                "Señala cuáles son instituciones de la Unión Europea:",
                "El Consejo de Europa no es una institución de la UE: es otra organización internacional.",
                "El Parlamento Europeo", true, "La Comisión Europea", true,
                "El Consejo Europeo", true, "El Consejo de Europa", false);
        etiquetar(p10, dificil);
        pregunta(Tema.TEMA_10,
                "¿Qué ley regula la promoción de la igualdad de género en Andalucía?",
                null,
                "Ley 12/2007, de 26 de noviembre", true, "Ley Orgánica 3/2007, de 22 de marzo", false,
                "Ley 13/2007, de 26 de noviembre", false, "Ley 9/2007, de 22 de octubre", false);

        log.info("DataSeed: {} usuarios, {} etiquetas, {} preguntas, {} tests, {} realizaciones, {} favoritos",
                usuarioRepository.count(), etiquetaRepository.count(), preguntaRepository.count(),
                testRepository.count(), realizacionRepository.count(), favoritoRepository.count());

        // #37 (David): fechas de actualización variadas. @UpdateTimestamp pisa lo que se ponga en el
        // builder, así que se cambian con un update JPQL, que no pasa por la entidad.
        fechaActualizacion(60, p1, p2, p3, p4);
        fechaActualizacion(15, p5, p6);
        fechaActualizacion(5, p7, p8);
    }

    /** #37 (David): asigna etiquetas a una pregunta ya guardada (se guarda al terminar la transacción). */
    private void etiquetar(Pregunta pregunta, Etiqueta... etiquetas) {
        pregunta.getEtiquetas().addAll(java.util.List.of(etiquetas));
    }

    /** #37 (David): pone la fecha de actualización de hace "diasAtras" días a esas preguntas. */
    private void fechaActualizacion(int diasAtras, Pregunta... preguntas) {
        entityManager.flush();
        entityManager.createQuery("update Pregunta p set p.fechaActualizacion = :fecha where p in :preguntas")
                .setParameter("fecha", LocalDateTime.now().minusDays(diasAtras))
                .setParameter("preguntas", java.util.List.of(preguntas))
                .executeUpdate();
    }

    private Etiqueta etiqueta(String nombre, ColorEtiqueta color) {
        return etiquetaRepository.save(Etiqueta.builder().nombre(nombre).color(color).build());
    }

        /**
     * HU-08 (Javi): realización finalizada de ejemplo, sin respuestas, hace "diasAtras" días.
     * Los tests de ejemplo tienen 4 preguntas, así que aciertos + fallos + enBlanco suman 4.
     */
    private void realizacionFinalizada(Usuario usuario, Test test, int diasAtras, double nota,
                                       int aciertos, int fallos, int enBlanco) {
        LocalDateTime inicio = LocalDateTime.now().minusDays(diasAtras);
        realizacionRepository.save(Realizacion.builder()
                .usuario(usuario)
                .test(test)
                .fechaInicio(inicio)
                .fechaFin(inicio.plusMinutes(8))
                .estado(EstadoRealizacion.FINALIZADA)
                .puntuacionObtenida(nota * 4 / 10)
                .puntuacionMaxima(4)
                .nota(nota)
                .aciertos(aciertos).fallos(fallos).enBlanco(enBlanco)
                .build());
    }

    /** Recibe pares (texto, esCorrecta) para no escribir 4 builders por pregunta. */
    private Pregunta pregunta(Tema tema, String enunciado, String explicacion, Object... textoYCorrecta) {
        Pregunta p = Pregunta.builder().tema(tema).enunciado(enunciado).explicacion(explicacion).build();
        for (int i = 0; i < textoYCorrecta.length; i += 2) {
            p.addOpcion(Opcion.builder()
                    .texto((String) textoYCorrecta[i])
                    .correcta((Boolean) textoYCorrecta[i + 1])
                    .build());
        }
        return preguntaRepository.save(p);
    }

    private Opcion correcta(Pregunta p) {
        return p.getOpciones().stream().filter(Opcion::isCorrecta).findFirst().orElseThrow();
    }

    private RespuestaUsuario respuestaUsuario(Pregunta p, Set<Opcion> marcadas, boolean ok, double puntos) {
        return RespuestaUsuario.builder()
                .pregunta(p)
                .opcionesMarcadas(new java.util.HashSet<>(marcadas))
                .correcta(ok)
                .puntos(puntos)
                .build();
    }

    
    /**
     * HU-07 (Javi): realización de ejemplo sin respuestas. Máximo fijo de 4 puntos; los puntos
     * obtenidos salen de la nota. Una realización EN_CURSO empieza hace unos minutos y no tiene fin.
     */
    private void realizacionSinRespuestas(Usuario usuario, Test test, EstadoRealizacion estado, int diasAtras,
                                          double nota, int aciertos, int fallos, int enBlanco) {
        boolean finalizada = estado == EstadoRealizacion.FINALIZADA;
        LocalDateTime inicio = finalizada
                ? LocalDateTime.now().minusDays(diasAtras)
                : LocalDateTime.now().minusMinutes(10);
        realizacionRepository.save(Realizacion.builder()
                .usuario(usuario)
                .test(test)
                .fechaInicio(inicio)
                .fechaFin(finalizada ? inicio.plusMinutes(8) : null)
                .estado(estado)
                .puntuacionObtenida(nota * 4 / 10)
                .puntuacionMaxima(4)
                .nota(nota)
                .aciertos(aciertos).fallos(fallos).enBlanco(enBlanco)
                .build());
    }
}
