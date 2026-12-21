package com.salesianostriana.dam.opify.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.salesianostriana.dam.opify.model.ColorEtiqueta;
import com.salesianostriana.dam.opify.model.Etiqueta;
import com.salesianostriana.dam.opify.model.Opcion;
import com.salesianostriana.dam.opify.model.PenalizacionFallo;
import com.salesianostriana.dam.opify.model.Pregunta;
import com.salesianostriana.dam.opify.model.Rol;
import com.salesianostriana.dam.opify.model.Tema;
import com.salesianostriana.dam.opify.model.Test;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.repository.EtiquetaRepository;
import com.salesianostriana.dam.opify.repository.PreguntaRepository;
import com.salesianostriana.dam.opify.repository.TestRepository;
import com.salesianostriana.dam.opify.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import tools.jackson.databind.json.JsonMapper;

/**
 * Datos de ejemplo opcionales del perfil "prod" (issue #30): los usuarios user y lucia, etiquetas,
 * preguntas reales del temario y tests (carga-inicial.json).
 *
 * El bean solo existe con opify.carga-demo=true (variable CARGA_DEMO); por defecto la BD queda limpia.
 * Idempotente: si ya hay preguntas no hace nada.
 */
@Slf4j
@Component
@Profile("prod")
@ConditionalOnProperty(name = "opify.carga-demo", havingValue = "true")
@Order(2) // Después de CargaInicial: el admin es el creador de los tests
@RequiredArgsConstructor
public class CargaDemo implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final EtiquetaRepository etiquetaRepository;
    private final PreguntaRepository preguntaRepository;
    private final TestRepository testRepository;
    private final PasswordEncoder passwordEncoder;
    private final JsonMapper jsonMapper;

    // Solo se lee si la demo está activada, porque sin ella este bean no existe
    @Value("${USER_PASSWORD}")
    private String userPassword;

    /** Estructura de carga-inicial.json. */
    record Datos(List<EtiquetaJson> etiquetas, List<PreguntaJson> preguntas, List<TestJson> tests) {}
    record EtiquetaJson(String nombre, ColorEtiqueta color) {}
    /** correcta = posición (desde 0) de la opción correcta. etiquetas es opcional (#37). */
    record PreguntaJson(String clave, Tema tema, List<String> etiquetas, String enunciado, String explicacion,
                        List<String> opciones, int correcta) {}
    record TestJson(String nombre, String descripcion, Integer tiempoLimiteMin,
                    PenalizacionFallo penalizacionFallo, List<String> etiquetas, List<String> preguntas) {}

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws IOException {
        if (preguntaRepository.count() > 0) {
            log.info("CargaDemo: la BD ya tiene preguntas, no se carga nada");
            return;
        }
        if (userPassword.isBlank()) {
            throw new IllegalStateException("USER_PASSWORD está vacía: es obligatoria con CARGA_DEMO=true");
        }

        Usuario admin = usuarioRepository.findFirstByRolOrderByIdAsc(Rol.ADMIN)
                .orElseThrow(() -> new IllegalStateException("CargaDemo: no hay ningún administrador"));
        crearSiNoExiste("Usuario", "Demo", "user");
        crearSiNoExiste("Lucía", "García", "lucia");

        Datos datos;
        try (InputStream json = new ClassPathResource("carga-inicial.json").getInputStream()) {
            datos = jsonMapper.readValue(json, Datos.class);
        }

        // La BD puede estar en uso: una etiqueta con el mismo nombre se reutiliza
        Map<String, Etiqueta> etiquetas = new HashMap<>();
        datos.etiquetas().forEach(e -> etiquetas.put(e.nombre(),
                etiquetaRepository.findByNombreIgnoreCase(e.nombre()).orElseGet(() -> etiquetaRepository.save(
                        Etiqueta.builder().nombre(e.nombre()).color(e.color()).build()))));

        Map<String, Pregunta> preguntas = new HashMap<>();
        datos.preguntas().forEach(p -> preguntas.put(p.clave(), preguntaRepository.save(pregunta(p, etiquetas))));

        for (TestJson t : datos.tests()) {
            Test test = Test.builder()
                    .nombre(t.nombre())
                    .descripcion(t.descripcion())
                    .tiempoLimiteMin(t.tiempoLimiteMin())
                    .penalizacionFallo(t.penalizacionFallo())
                    .publicado(true)
                    .creadoPor(admin)
                    .build();
            t.etiquetas().forEach(nombre -> test.addEtiqueta(buscar(etiquetas, nombre, t.nombre())));
            t.preguntas().forEach(clave -> test.addPregunta(buscar(preguntas, clave, t.nombre()), 1.0));
            testRepository.save(test);
        }

        log.info("CargaDemo: cargados {} etiquetas, {} preguntas y {} tests",
                etiquetas.size(), preguntas.size(), datos.tests().size());
    }

    /** Alguien puede haberse registrado ya con ese nombre o ese email: entonces no se toca. */
    private void crearSiNoExiste(String nombre, String apellidos, String username) {
        String email = username + "@opify.dam";
        if (usuarioRepository.existsByUsername(username) || usuarioRepository.existsByEmail(email)) {
            return;
        }
        usuarioRepository.save(Usuario.builder()
                .nombre(nombre)
                .apellidos(apellidos)
                .username(username)
                .email(email)
                .password(passwordEncoder.encode(userPassword))
                .rol(Rol.USER)
                .build());
    }

    /** Si el JSON está mal, falla al arrancar con un mensaje que dice qué pregunta es (y no se guarda nada). */
    private Pregunta pregunta(PreguntaJson p, Map<String, Etiqueta> etiquetas) {
        if (p.correcta() < 0 || p.correcta() >= p.opciones().size()) {
            throw new IllegalStateException("carga-inicial.json: la pregunta '" + p.clave()
                    + "' no tiene una opción correcta válida");
        }
        if (p.tema() == null) {
            throw new IllegalStateException("carga-inicial.json: la pregunta '" + p.clave() + "' no tiene tema");
        }
        Pregunta pregunta = Pregunta.builder().tema(p.tema()).enunciado(p.enunciado()).explicacion(p.explicacion()).build();
        if (p.etiquetas() != null) {
            p.etiquetas().forEach(nombre -> pregunta.getEtiquetas().add(buscar(etiquetas, nombre, p.clave())));
        }
        for (int i = 0; i < p.opciones().size(); i++) {
            pregunta.addOpcion(Opcion.builder().texto(p.opciones().get(i)).correcta(i == p.correcta()).build());
        }
        return pregunta;
    }

    /** donde = el test o la pregunta que hace referencia a la clave, para el mensaje de error. */
    private static <T> T buscar(Map<String, T> mapa, String clave, String donde) {
        T valor = mapa.get(clave);
        if (valor == null) {
            throw new IllegalStateException("carga-inicial.json: '" + donde + "' usa '" + clave
                    + "', que no existe");
        }
        return valor;
    }
}
