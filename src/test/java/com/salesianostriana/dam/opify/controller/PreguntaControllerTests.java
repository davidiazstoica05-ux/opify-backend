package com.salesianostriana.dam.opify.controller;

import com.jayway.jsonpath.JsonPath;
import com.salesianostriana.dam.opify.repository.EtiquetaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDate;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * #37: búsqueda avanzada del banco de preguntas. Usa las 11 preguntas del DataSeed
 * (ver el bloque "#37 (David)"): p1-p4 TEMA_1, 2 múltiples, 3 huérfanas, 4 en 2 tests...
 */
@SpringBootTest
@Transactional
class PreguntaControllerTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private EtiquetaRepository etiquetaRepository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    // ---------- Filtros por separado ----------

    @Test
    void sinFiltrosDevuelveTodoElBanco() throws Exception {
        buscar("").andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(11));
    }

    @Test
    void textoSinTildesNiMayusculas() throws Exception {
        buscar("texto=CONSTITUCION").andExpect(jsonPath("$.totalElements").value(4));
    }

    @Test
    void porTema() throws Exception {
        buscar("tema=TEMA_1")
                .andExpect(jsonPath("$.totalElements").value(4))
                .andExpect(jsonPath("$.content[*].tema.codigo", everyItem(is("TEMA_1"))))
                .andExpect(jsonPath("$.content[0].tema.numero").value(1));
    }

    @Test
    void porVariasEtiquetasEsUnOr() throws Exception {
        // Estatuto: p5-p8; Difícil: p7 y p10 => 5 preguntas, sin repetir p7
        buscar("etiquetas=" + etiqueta("Estatuto de Andalucía") + "," + etiqueta("Difícil"))
                .andExpect(jsonPath("$.totalElements").value(5));
    }

    @Test
    void porTipo() throws Exception {
        buscar("tipo=MULTIPLE")
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.content[*].tipo", everyItem(is("MULTIPLE"))));
        buscar("tipo=UNICA").andExpect(jsonPath("$.totalElements").value(9));
    }

    @Test
    void porEstado() throws Exception {
        buscar("estado=HUERFANA")
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.content[*].vecesUsada", everyItem(is(0))));
        buscar("estado=USADA").andExpect(jsonPath("$.totalElements").value(8));
    }

    @Test
    void porMinimoDeUsos() throws Exception {
        buscar("minUsos=2")
                .andExpect(jsonPath("$.totalElements").value(4))
                .andExpect(jsonPath("$.content[*].vecesUsada", everyItem(is(2))));
    }

    @Test
    void porFechasConLasDosIncluidas() throws Exception {
        // p5 y p6 se actualizaron hace 15 días
        LocalDate hoy = LocalDate.now();
        buscar("desde=" + hoy.minusDays(15) + "&hasta=" + hoy.minusDays(15))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void combinacionDeFiltros() throws Exception {
        buscar("tema=TEMA_1&minUsos=2&tipo=UNICA").andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void huerfanaUsadaDosVecesNoDaResultados() throws Exception {
        // Pantalla A6c: 200 con la página vacía, no un error
        buscar("estado=HUERFANA&minUsos=2")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.content").isEmpty());
    }

    // ---------- Orden ----------

    @Test
    void ordenPorVecesUsadaDesc() throws Exception {
        buscar("sort=vecesUsada,desc&size=50")
                .andExpect(jsonPath("$.content[0].vecesUsada").value(2))
                .andExpect(jsonPath("$.content[10].vecesUsada").value(0));
    }

    @Test
    void ordenPorTemaVaPorNumero() throws Exception {
        // Por el nombre del enum, TEMA_10 iría justo después de TEMA_1
        buscar("sort=tema,asc&size=50")
                .andExpect(jsonPath("$.content[0].tema.numero").value(1))
                .andExpect(jsonPath("$.content[10].tema.numero").value(10));
    }

    @Test
    void porDefectoLasMasRecientesPrimero() throws Exception {
        buscar("size=50").andExpect(jsonPath("$.content[10].tema.codigo").value("TEMA_1"));
    }

    // ---------- Errores (400 con Problem Details) ----------

    @Test
    void ordenarPorUnCampoNoPermitidoDa400() throws Exception {
        buscar("sort=explicacion,asc").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://opify.dam/errores/peticion-incorrecta"));
    }

    @Test
    void desdePosteriorAHastaDa400() throws Exception {
        buscar("desde=2026-12-10&hasta=2026-12-01").andExpect(status().isBadRequest());
    }

    @Test
    void minUsosNegativoDa400() throws Exception {
        buscar("minUsos=-1").andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores[0].campo").value("minUsos"));
    }

    @Test
    void tipoDesconocidoDa400() throws Exception {
        buscar("tipo=FOO").andExpect(status().isBadRequest());
    }

    // ---------- Temas ----------

    @Test
    void temasOrdenadosPorNumeroParaCualquierUsuario() throws Exception {
        mvc.perform(get("/temas").header(HttpHeaders.AUTHORIZATION, token("user", "user1234")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(10))
                .andExpect(jsonPath("$[0].codigo").value("TEMA_1"))
                .andExpect(jsonPath("$[9].numero").value(10));
    }

    @Test
    void temasSinTokenDa401() throws Exception {
        mvc.perform(get("/temas")).andExpect(status().isUnauthorized());
    }

    // ---------- Crear con tema y etiquetas ----------

    @Test
    void crearConTemaYEtiquetas() throws Exception {
        mvc.perform(post("/preguntas").header(HttpHeaders.AUTHORIZATION, token("admin", "admin1234"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"enunciado":"¿Pregunta nueva?","tema":"TEMA_7",
                                 "etiquetaIds":[%d],
                                 "opciones":[{"texto":"Sí","correcta":true},{"texto":"No","correcta":false}]}
                                """.formatted(etiqueta("Fácil"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tema.codigo").value("TEMA_7"))
                .andExpect(jsonPath("$.etiquetas[0].nombre").value("Fácil"))
                .andExpect(jsonPath("$.tipo").value("UNICA"))
                .andExpect(jsonPath("$.vecesUsada").value(0))
                .andExpect(jsonPath("$.fechaActualizacion").isNotEmpty());
    }

    @Test
    void crearSinTemaDa400() throws Exception {
        mvc.perform(post("/preguntas").header(HttpHeaders.AUTHORIZATION, token("admin", "admin1234"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"enunciado":"¿Sin tema?",
                                 "opciones":[{"texto":"Sí","correcta":true},{"texto":"No","correcta":false}]}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores[0].campo").value("tema"));
    }

    @Test
    void crearConEtiquetaInexistenteDa400() throws Exception {
        mvc.perform(post("/preguntas").header(HttpHeaders.AUTHORIZATION, token("admin", "admin1234"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"enunciado":"¿Etiqueta mala?","tema":"TEMA_1","etiquetaIds":[999999],
                                 "opciones":[{"texto":"Sí","correcta":true},{"texto":"No","correcta":false}]}
                                """))
                .andExpect(status().isBadRequest());
    }

    // ---------- Ayudas ----------

    private ResultActions buscar(String query) throws Exception {
        MockHttpServletRequestBuilder req = get("/preguntas?" + query)
                .header(HttpHeaders.AUTHORIZATION, token("admin", "admin1234"));
        return mvc.perform(req);
    }

    private long etiqueta(String nombre) {
        return etiquetaRepository.findByNombreIgnoreCase(nombre).orElseThrow().getId();
    }

    private String token(String username, String password) throws Exception {
        String login = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"%s\",\"password\":\"%s\"}".formatted(username, password)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return "Bearer " + JsonPath.read(login, "$.token");
    }
}
