package com.salesianostriana.dam.opify.controller;

import com.jayway.jsonpath.JsonPath;
import com.salesianostriana.dam.opify.model.Usuario;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Registro, login y protección de rutas de punta a punta, con la cadena de seguridad real
 * y los usuarios del DataSeed. @Transactional deshace los cambios al acabar cada test.
 */
@SpringBootTest
@Transactional
class AuthControllerTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    // ---------- Registro ----------

    @Test
    void registroCreaUnUsuarioConRolUser() throws Exception {
        registrar("nueva", "nueva@opify.dam", "clave1234", "clave1234")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("nueva"))
                .andExpect(jsonPath("$.rol").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());

        // La contraseña se guarda cifrada y sirve para entrar.
        assertThat(usuarioRepository.findByUsername("nueva").orElseThrow().getPassword())
                .startsWith("{bcrypt}");
        login("nueva", "clave1234").andExpect(status().isOk());
    }

    @Test
    void registroConUsernameOEmailRepetidoDa409() throws Exception {
        registrar("user", "otro@opify.dam", "clave1234", "clave1234")
                .andExpect(status().isConflict());
        registrar("otro", "user@opify.dam", "clave1234", "clave1234")
                .andExpect(status().isConflict());
    }

    @Test
    void registroConDatosNoValidosDa400() throws Exception {
        registrar("nueva", "esto-no-es-un-email", "corta", "corta")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores").isArray());
        registrar("nueva", "nueva@opify.dam", "clave1234", "otra12345")
                .andExpect(status().isBadRequest());
        // 40 "ñ" son 80 bytes: más de lo que admite BCrypt.
        registrar("nueva", "nueva@opify.dam", "ñ".repeat(40), "ñ".repeat(40))
                .andExpect(status().isBadRequest());
    }

    @Test
    void registroSinApellidosDa400() throws Exception {
        for (String apellidos : new String[]{"", "\"apellidos\":null,", "\"apellidos\":\"   \","}) {
            mvc.perform(post("/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {"nombre":"Prueba",%s"username":"nueva","email":"nueva@opify.dam",
                                     "password":"clave1234","verifyPassword":"clave1234"}
                                    """.formatted(apellidos)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errores[*].campo").value(hasItem("apellidos")));
        }
    }

    // ---------- Login ----------

    @Test
    void loginDevuelveTokenYUsuario() throws Exception {
        login("user", "user1234")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.usuario.username").value("user"))
                .andExpect(jsonPath("$.usuario.ultimoAcceso").isNotEmpty());
    }

    @Test
    void loginFallidoDaSiempreElMismo401() throws Exception {
        desactivar("lucia");

        for (ResultActions intento : new ResultActions[]{
                login("user", "mala"),
                login("no-existe", "user1234"),
                login("lucia", "lucia1234")}) {
            intento.andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.detail").value("Usuario o contraseña incorrectos"));
        }
    }

    // ---------- Rutas protegidas ----------

    @Test
    void sinTokenDa401EnProblemDetails() throws Exception {
        mvc.perform(get("/tests"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://opify.dam/errores/no-autenticado"));
    }

    @Test
    void conTokenSeAccede() throws Exception {
        getConToken("/tests", token("user", "user1234"))
                .andExpect(status().isOk());
    }

    @Test
    void conTokenManipuladoDa401() throws Exception {
        String[] partes = token("user", "user1234").split("\\.");
        String[] otro = token("admin", "admin1234").split("\\.");
        // Payload de admin con la firma de user.
        String manipulado = partes[0] + "." + otro[1] + "." + partes[2];

        getConToken("/admin/resumen", manipulado)
                .andExpect(status().isUnauthorized());
    }

    @Test
    void elTokenDeUnUsuarioDesactivadoDejaDeValer() throws Exception {
        String token = token("lucia", "lucia1234");
        desactivar("lucia");

        getConToken("/tests", token)
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminSoloParaElRolAdmin() throws Exception {
        getConToken("/admin/resumen", token("user", "user1234"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("https://opify.dam/errores/sin-permiso"));
        getConToken("/admin/resumen", token("admin", "admin1234"))
                .andExpect(status().isOk());
    }

    // ---------- Mi cuenta ----------

    @Test
    void meDevuelveElUsuarioDelToken() throws Exception {
        getConToken("/auth/me", token("admin", "admin1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin"))
                .andExpect(jsonPath("$.password").doesNotExist());
        getConToken("/auth/me", token("lucia", "lucia1234"))
                .andExpect(jsonPath("$.username").value("lucia"));
        mvc.perform(get("/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void cambiarPasswordSustituyeLaAnterior() throws Exception {
        cambiarPassword(token("user", "user1234"), "user1234", "nueva1234", "nueva1234")
                .andExpect(status().isNoContent());

        login("user", "user1234").andExpect(status().isUnauthorized());
        login("user", "nueva1234").andExpect(status().isOk());
    }

    @Test
    void cambiarPasswordConDatosMalosDa400() throws Exception {
        String token = token("user", "user1234");

        cambiarPassword(token, "mala", "nueva1234", "nueva1234").andExpect(status().isBadRequest());
        cambiarPassword(token, "user1234", "nueva1234", "otra12345").andExpect(status().isBadRequest());
        cambiarPassword(token, "user1234", "corta", "corta").andExpect(status().isBadRequest());
        cambiarPassword(token, "user1234", "ñ".repeat(40), "ñ".repeat(40)).andExpect(status().isBadRequest());

        login("user", "user1234").andExpect(status().isOk());
    }

    // ---------- Ayudas ----------

    private ResultActions registrar(String username, String email, String password, String verify)
            throws Exception {
        return mvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"nombre":"Prueba","apellidos":"Apellido","username":"%s","email":"%s","password":"%s","verifyPassword":"%s"}
                        """.formatted(username, email, password, verify)));
    }

    private ResultActions login(String username, String password) throws Exception {
        return mvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"username":"%s","password":"%s"}
                        """.formatted(username, password)));
    }

    private String token(String username, String password) throws Exception {
        String cuerpo = login(username, password)
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(cuerpo, "$.token");
    }

    private ResultActions getConToken(String url, String token) throws Exception {
        return mvc.perform(get(url).header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    private ResultActions cambiarPassword(String token, String actual, String nueva, String repetida)
            throws Exception {
        return mvc.perform(put("/auth/password")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"oldPassword":"%s","newPassword":"%s","verifyNewPassword":"%s"}
                        """.formatted(actual, nueva, repetida)));
    }

    private void desactivar(String username) {
        Usuario usuario = usuarioRepository.findByUsername(username).orElseThrow();
        usuario.setActivo(false);
        usuarioRepository.saveAndFlush(usuario);
    }
}
