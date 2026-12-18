package com.salesianostriana.dam.opify.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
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
 * Datos iniciales del perfil "prod" (issue #30): usuarios, etiquetas, preguntas reales del temario y tests.
 *
 * Idempotente: si ya hay usuarios no hace nada, así reiniciar el contenedor no duplica datos.
 * Las preguntas y los tests están en carga-inicial.json; las contraseñas salen de variables de entorno.
 * Es una clase aparte de DataSeed porque aquel borra y recarga en cada arranque (solo vale para H2).
 */
@Slf4j
@Component
@Profile("prod")
@RequiredArgsConstructor
public class CargaInicial implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final EtiquetaRepository etiquetaRepository;
    private final PreguntaRepository preguntaRepository;
    private final TestRepository testRepository;
    private final PasswordEncoder passwordEncoder;
    private final JsonMapper jsonMapper;

    // Sin valor por defecto: si falta la variable, el back no arranca
    @Value("${ADMIN_PASSWORD}")
    private String adminPassword;

    @Value("${USER_PASSWORD}")
    private String userPassword;

    /** Estructura de carga-inicial.json. */
    record Datos(List<EtiquetaJson> etiquetas, List<PreguntaJson> preguntas, List<TestJson> tests) {}
    record EtiquetaJson(String nombre, ColorEtiqueta color) {}
    /** correcta = posición (desde 0) de la opción correcta. */
    record PreguntaJson(String clave, String enunciado, String explicacion, List<String> opciones, int correcta) {}
    record TestJson(String nombre, String descripcion, Integer tiempoLimiteMin,
                    PenalizacionFallo penalizacionFallo, List<String> etiquetas, List<String> preguntas) {}

    @Override
    @Transactional
    public void run(ApplicationArguments args) throws IOException {
        if (usuarioRepository.count() > 0) {
            log.info("CargaInicial: la BD ya tiene usuarios, no se carga nada");
            return;
        }

        Usuario admin = usuario("Administrador", "admin", adminPassword, Rol.ADMIN);
        usuario("Usuario", "user", userPassword, Rol.USER);
        usuario("Lucía", "lucia", userPassword, Rol.USER);

        Datos datos;
        try (InputStream json = new ClassPathResource("carga-inicial.json").getInputStream()) {
            datos = jsonMapper.readValue(json, Datos.class);
        }

        Map<String, Etiqueta> etiquetas = new HashMap<>();
        datos.etiquetas().forEach(e -> etiquetas.put(e.nombre(),
                etiquetaRepository.save(Etiqueta.builder().nombre(e.nombre()).color(e.color()).build())));

        Map<String, Pregunta> preguntas = new HashMap<>();
        datos.preguntas().forEach(p -> preguntas.put(p.clave(), preguntaRepository.save(pregunta(p))));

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

        log.info("CargaInicial: 3 usuarios, {} etiquetas, {} preguntas y {} tests",
                etiquetas.size(), preguntas.size(), datos.tests().size());
    }

    private Usuario usuario(String nombre, String username, String password, Rol rol) {
        return usuarioRepository.save(Usuario.builder()
                .nombre(nombre)
                .username(username)
                .email(username + "@opify.dam")
                .password(passwordEncoder.encode(password))
                .rol(rol)
                .build());
    }

    /** Si el JSON está mal, falla al arrancar con un mensaje que dice qué pregunta es (y no se guarda nada). */
    private Pregunta pregunta(PreguntaJson p) {
        if (p.correcta() < 0 || p.correcta() >= p.opciones().size()) {
            throw new IllegalStateException("carga-inicial.json: la pregunta '" + p.clave()
                    + "' no tiene una opción correcta válida");
        }
        Pregunta pregunta = Pregunta.builder().enunciado(p.enunciado()).explicacion(p.explicacion()).build();
        for (int i = 0; i < p.opciones().size(); i++) {
            pregunta.addOpcion(Opcion.builder().texto(p.opciones().get(i)).correcta(i == p.correcta()).build());
        }
        return pregunta;
    }

    private static <T> T buscar(Map<String, T> mapa, String clave, String test) {
        T valor = mapa.get(clave);
        if (valor == null) {
            throw new IllegalStateException("carga-inicial.json: el test '" + test + "' usa '" + clave
                    + "', que no existe");
        }
        return valor;
    }
}
