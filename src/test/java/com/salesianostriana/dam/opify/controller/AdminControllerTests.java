package com.salesianostriana.dam.opify.controller;

import com.jayway.jsonpath.JsonPath;
import com.salesianostriana.dam.opify.model.EstadoRealizacion;
import com.salesianostriana.dam.opify.model.Realizacion;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.repository.RealizacionRepository;
import com.salesianostriana.dam.opify.repository.TestRepository;
import com.salesianostriana.dam.opify.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * HU-13: panel de administración (GET /admin/resumen), de punta a punta.
 *
 * Las fechas del DataSeed son relativas a hoy, así que "este mes" cambia según el día en que
 * se ejecute. Por eso cada test borra las realizaciones y crea las suyas.
 * @Transactional deshace los cambios al acabar cada test.
 */
@SpringBootTest
@Transactional
class AdminControllerTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private TestRepository testRepository;

    @Autowired
    private RealizacionRepository realizacionRepository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        realizacionRepository.deleteAll();
    }

    // ---------- Seguridad ----------

    @Test
    void sinTokenDa401() throws Exception {
        mvc.perform(get("/admin/resumen"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void unUserRecibe403() throws Exception {
        mvc.perform(get("/admin/resumen")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token("user", "user1234")))
                .andExpect(status().isForbidden());
    }

    // ---------- Tarjetas ----------

    @Test
    void losTotalesCoincidenConLaBaseDeDatos() throws Exception {
        resumen()
                .andExpect(jsonPath("$.totalUsuarios").value((int) usuarioRepository.count()))
                .andExpect(jsonPath("$.totalTests").value((int) testRepository.count()))
                .andExpect(jsonPath("$.testsPublicados").value((int) testRepository.countByPublicadoTrue()))
                // Las preguntas del DataSeed tienen 4 opciones cada una.
                .andExpect(jsonPath("$.mediaOpciones").value(4.0));
    }

    @Test
    void sinRealizacionesLaNotaMediaEsNull() throws Exception {
        resumen()
                .andExpect(jsonPath("$.totalRealizaciones").value(0))
                .andExpect(jsonPath("$.realizacionesMes").value(0))
                .andExpect(jsonPath("$.notaMediaMes").value(nullValue()))
                .andExpect(jsonPath("$.testsMasRealizados").isEmpty());
    }

    @Test
    void elMesCuentaLasIniciadasYLaNotaSoloLasFinalizadas() throws Exception {
        LocalDateTime mesPasado = LocalDate.now().withDayOfMonth(1).atStartOfDay().minusDays(1);
        com.salesianostriana.dam.opify.model.Test test = testRepository.findAll().getFirst();

        realizacion(test, LocalDateTime.now(), EstadoRealizacion.FINALIZADA, 10);
        realizacion(test, LocalDateTime.now(), EstadoRealizacion.FINALIZADA, 5);
        realizacion(test, LocalDateTime.now(), EstadoRealizacion.EN_CURSO, 0);
        realizacion(test, mesPasado, EstadoRealizacion.FINALIZADA, 1);

        resumen()
                .andExpect(jsonPath("$.totalRealizaciones").value(4))
                .andExpect(jsonPath("$.realizacionesMes").value(3))
                .andExpect(jsonPath("$.notaMediaMes").value(7.5));
    }

    // ---------- Gráfica ----------

    @Test
    void laGraficaTraeSiempre14DiasConCeros() throws Exception {
        LocalDate hoy = LocalDate.now();
        com.salesianostriana.dam.opify.model.Test test = testRepository.findAll().getFirst();

        realizacion(test, hoy.atStartOfDay(), EstadoRealizacion.FINALIZADA, 5);
        realizacion(test, hoy.atStartOfDay(), EstadoRealizacion.EN_CURSO, 0);
        realizacion(test, hoy.minusDays(13).atStartOfDay(), EstadoRealizacion.FINALIZADA, 5);
        // Ya fuera de la ventana: no debe aparecer.
        realizacion(test, hoy.minusDays(14).atTime(23, 59), EstadoRealizacion.FINALIZADA, 5);

        resumen()
                .andExpect(jsonPath("$.realizacionesPorDia.length()").value(14))
                .andExpect(jsonPath("$.realizacionesPorDia[0].fecha").value(hoy.minusDays(13).toString()))
                .andExpect(jsonPath("$.realizacionesPorDia[0].total").value(1))
                .andExpect(jsonPath("$.realizacionesPorDia[1].total").value(0))
                .andExpect(jsonPath("$.realizacionesPorDia[13].fecha").value(hoy.toString()))
                .andExpect(jsonPath("$.realizacionesPorDia[13].total").value(2));
    }

    // ---------- Top de tests ----------

    @Test
    void elTopEstaOrdenadoYTieneComoMucho4() throws Exception {
        // 5 tests con 5, 4, 3, 2 y 1 realizaciones: el último se queda fuera.
        for (int veces = 1; veces <= 5; veces++) {
            com.salesianostriana.dam.opify.model.Test test = testRepository.save(
                    com.salesianostriana.dam.opify.model.Test.builder().nombre("Top " + veces).build());
            for (int i = 0; i < veces; i++) {
                realizacion(test, LocalDateTime.now(), EstadoRealizacion.FINALIZADA, 5);
            }
        }

        resumen()
                .andExpect(jsonPath("$.testsMasRealizados[*].nombre")
                        .value(contains("Top 5", "Top 4", "Top 3", "Top 2")))
                .andExpect(jsonPath("$.testsMasRealizados[*].total").value(contains(5, 4, 3, 2)))
                .andExpect(jsonPath("$.testsMasRealizados[0].testId").isNumber());
    }

    // ---------- Usuarios ----------

    @Test
    void elUsuarioRecienCreadoSaleElPrimeroYSinPassword() throws Exception {
        int antes = JsonPath.<Integer>read(cuerpoResumen(), "$.usuariosNuevosMes");
        usuarioRepository.save(Usuario.builder()
                .nombre("Nueva").apellidos("Usuaria").username("nueva").email("nueva@opify.dam").password("x").build());

        resumen()
                .andExpect(jsonPath("$.usuariosNuevosMes").value(antes + 1))
                .andExpect(jsonPath("$.ultimosUsuarios.length()").value(3))
                .andExpect(jsonPath("$.ultimosUsuarios[0].username").value("nueva"))
                .andExpect(jsonPath("$.ultimosUsuarios[0].password").doesNotExist());
    }

    // ---------- Ayudas ----------

    private void realizacion(com.salesianostriana.dam.opify.model.Test test, LocalDateTime inicio,
                             EstadoRealizacion estado, double nota) {
        realizacionRepository.save(Realizacion.builder()
                .usuario(usuarioRepository.findByUsername("user").orElseThrow())
                .test(test)
                .fechaInicio(inicio)
                .estado(estado)
                .nota(nota)
                .build());
    }

    private ResultActions resumen() throws Exception {
        return mvc.perform(get("/admin/resumen")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token("admin", "admin1234")))
                .andExpect(status().isOk());
    }

    private String cuerpoResumen() throws Exception {
        return resumen().andReturn().getResponse().getContentAsString();
    }

    private String token(String username, String password) throws Exception {
        String cuerpo = mvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"%s"}
                                """.formatted(username, password)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(cuerpo, "$.token");
    }
}
