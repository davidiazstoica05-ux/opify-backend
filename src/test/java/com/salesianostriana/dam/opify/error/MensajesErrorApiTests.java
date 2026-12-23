package com.salesianostriana.dam.opify.error;

import com.jayway.jsonpath.JsonPath;
import com.salesianostriana.dam.opify.model.Realizacion;
import com.salesianostriana.dam.opify.repository.RealizacionRepository;
import com.salesianostriana.dam.opify.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Mensajes externalizados en messages.properties (AD-RA03.b): comprueba de punta a punta
 * que cada tipo de error sale con su código HTTP, su type y el texto exacto, ya resuelto
 * desde el properties. Usa los usuarios del DataSeed (user, lucia y admin).
 */
@SpringBootTest
@Transactional
class MensajesErrorApiTests {

    private static final String TYPE = "https://opify.dam/errores/";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RealizacionRepository realizacionRepository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    /** 404: el id sale tal cual (1234) y no con formato de número (1.234). */
    @Test
    void noEncontradaConIdGrandeNoFormateaElNumero() throws Exception {
        mvc.perform(get("/tests/1234").header(HttpHeaders.AUTHORIZATION, bearer("user", "user1234")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value(TYPE + "no-encontrada"))
                .andExpect(jsonPath("$.title").value("Entidad no encontrada"))
                .andExpect(jsonPath("$.detail").value("No existe test con id 1234"));
    }

    /** 409: el mismo texto que antes, ahora desde la clave error.usuario.email-repetido. */
    @Test
    void conflictoEmailRepetido() throws Exception {
        registrar("{\"nombre\":\"Prueba\",\"apellidos\":\"Apellido\",\"username\":\"nuevo\","
                + "\"email\":\"user@opify.dam\",\"password\":\"clave1234\",\"verifyPassword\":\"clave1234\"}")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type").value(TYPE + "conflicto"))
                .andExpect(jsonPath("$.title").value("Conflicto con datos existentes"))
                .andExpect(jsonPath("$.detail").value("Ya existe un usuario con ese email"));
    }

    /** 400 de negocio con argumento y comillas simples (en el properties van como ''{0}''). */
    @Test
    void peticionIncorrectaOrdenNoPermitido() throws Exception {
        mvc.perform(get("/preguntas?sort=explicacion,asc")
                        .header(HttpHeaders.AUTHORIZATION, bearer("admin", "admin1234")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value(TYPE + "peticion-incorrecta"))
                .andExpect(jsonPath("$.title").value("Petición incorrecta"))
                .andExpect(jsonPath("$.detail").value("No se puede ordenar por 'explicacion'. "
                        + "Campos permitidos: fechaActualizacion, enunciado, vecesUsada, tema"));
    }

    /** 400 de validación: los textos de errores[].mensaje salen del properties con {max} ya sustituido. */
    @Test
    void validacionDevuelveMensajesDelProperties() throws Exception {
        registrar("{\"nombre\":\"" + "a".repeat(61) + "\",\"apellidos\":\"\",\"username\":\"nuevo\","
                + "\"email\":\"no-es-un-email\",\"password\":\"clave1234\",\"verifyPassword\":\"clave1234\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value(TYPE + "validacion"))
                .andExpect(jsonPath("$.title").value("Datos no válidos"))
                .andExpect(jsonPath("$.detail").value("Hay campos con errores de validación"))
                .andExpect(jsonPath("$.errores[?(@.campo == 'nombre')].mensaje")
                        .value(hasItem("no puede tener más de 60 caracteres")))
                .andExpect(jsonPath("$.errores[?(@.campo == 'apellidos')].mensaje")
                        .value(hasItem("es obligatorio")))
                .andExpect(jsonPath("$.errores[?(@.campo == 'email')].mensaje")
                        .value(hasItem("debe ser un email válido")));
    }

    /**
     * 403: lucia intenta borrar una realización de user. Mantiene el formato de antes: type about:blank,
     * que Jackson no escribe en el JSON por ser el valor por defecto, y el title estándar "Forbidden".
     */
    @Test
    void borrarRealizacionAjenaDa403() throws Exception {
        Long idDeUser = usuarioRepository.findByUsername("user").orElseThrow().getId();
        Realizacion deUser = realizacionRepository.findByUsuarioId(idDeUser, PageRequest.of(0, 1))
                .getContent().getFirst();

        mvc.perform(delete("/realizaciones/" + deUser.getId())
                        .header(HttpHeaders.AUTHORIZATION, bearer("lucia", "lucia1234")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").doesNotExist())
                .andExpect(jsonPath("$.title").value("Forbidden"))
                .andExpect(jsonPath("$.detail").value("No puedes borrar una realización de otro usuario"));
    }

    // ---------- Ayudas ----------

    private org.springframework.test.web.servlet.ResultActions registrar(String json) throws Exception {
        return mvc.perform(post("/auth/register").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private String bearer(String username, String password) throws Exception {
        String cuerpo = mvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, password)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(cuerpo, "$.token");
    }
}
