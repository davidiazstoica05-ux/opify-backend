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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * HU-03: editar mi perfil (PUT /auth/me) y darme de baja (DELETE /auth/me), de punta a punta,
 * con la cadena de seguridad real y los usuarios del DataSeed:
 * user (Pablo Opositor, user@opify.dam), lucia (lucia@opify.dam) y admin.
 * @Transactional deshace los cambios al acabar cada test.
 */
@SpringBootTest
@Transactional
class PerfilControllerTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    // ---------- PUT /auth/me ----------

    @Test
    void editarPerfilCambiaLosDatos() throws Exception {
        editarPerfil(token("user", "user1234"), """
                {"nombre":"Pablo Nuevo","apellidos":"Pérez","email":"pablo@opify.dam"}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Pablo Nuevo"))
                .andExpect(jsonPath("$.apellidos").value("Pérez"))
                .andExpect(jsonPath("$.email").value("pablo@opify.dam"))
                // El username y el rol no se tocan, y nunca se devuelve la contraseña.
                .andExpect(jsonPath("$.username").value("user"))
                .andExpect(jsonPath("$.rol").value("USER"))
                .andExpect(jsonPath("$.password").doesNotExist());

        Usuario guardado = usuario("user");
        assertThat(guardado.getNombre()).isEqualTo("Pablo Nuevo");
        assertThat(guardado.getEmail()).isEqualTo("pablo@opify.dam");
    }

    @Test
    void editarPerfilConSuPropioEmailNoEsConflicto() throws Exception {
        editarPerfil(token("user", "user1234"), """
                {"nombre":"Pablo","apellidos":"Opositor","email":"user@opify.dam"}
                """)
                .andExpect(status().isOk());
    }

    @Test
    void editarPerfilConElEmailDeOtroDa409() throws Exception {
        editarPerfil(token("user", "user1234"), """
                {"nombre":"Pablo","apellidos":"Opositor","email":"lucia@opify.dam"}
                """)
                .andExpect(status().isConflict());

        assertThat(usuario("user").getEmail()).isEqualTo("user@opify.dam");
    }

    @Test
    void editarPerfilQuitaEspacios() throws Exception {
        editarPerfil(token("user", "user1234"), """
                {"nombre":"  Pablo  ","apellidos":"  Opositor  ","email":"user@opify.dam"}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Pablo"))
                .andExpect(jsonPath("$.apellidos").value("Opositor"));

        assertThat(usuario("user").getApellidos()).isEqualTo("Opositor");
    }

    @Test
    void losApellidosSonObligatorios() throws Exception {
        String token = token("user", "user1234");

        // null, sin el campo, vacío y solo espacios: los cuatro los rechaza @NotBlank.
        for (String json : new String[]{
                """
                {"nombre":"Pablo","apellidos":null,"email":"user@opify.dam"}""",
                """
                {"nombre":"Pablo","email":"user@opify.dam"}""",
                """
                {"nombre":"Pablo","apellidos":"","email":"user@opify.dam"}""",
                """
                {"nombre":"Pablo","apellidos":"   ","email":"user@opify.dam"}"""}) {
            editarPerfil(token, json)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errores[*].campo").value(hasItem("apellidos")));
        }

        assertThat(usuario("user").getApellidos()).isEqualTo("Opositor");
    }

    @Test
    void elNombreEsObligatorio() throws Exception {
        String token = token("user", "user1234");

        // null, sin el campo, vacío y solo espacios: los cuatro los rechaza @NotBlank.
        for (String json : new String[]{
                """
                {"nombre":null,"apellidos":"Opositor","email":"user@opify.dam"}""",
                """
                {"apellidos":"Opositor","email":"user@opify.dam"}""",
                """
                {"nombre":"","apellidos":"Opositor","email":"user@opify.dam"}""",
                """
                {"nombre":"   ","apellidos":"Opositor","email":"user@opify.dam"}"""}) {
            editarPerfil(token, json)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errores[*].campo").value(hasItem("nombre")));
        }

        assertThat(usuario("user").getNombre()).isEqualTo("Pablo");
    }

    @Test
    void elEmailEsObligatorioYValido() throws Exception {
        String token = token("user", "user1234");

        for (String json : new String[]{
                """
                {"nombre":"Pablo","apellidos":"Opositor","email":null}""",
                """
                {"nombre":"Pablo","apellidos":"Opositor"}""",
                """
                {"nombre":"Pablo","apellidos":"Opositor","email":""}""",
                """
                {"nombre":"Pablo","apellidos":"Opositor","email":"esto-no-es-un-email"}"""}) {
            editarPerfil(token, json)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errores[*].campo").value(hasItem("email")));
        }

        assertThat(usuario("user").getEmail()).isEqualTo("user@opify.dam");
    }

    @Test
    void editarPerfilSinTokenDa401() throws Exception {
        mvc.perform(put("/auth/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"nombre":"Pablo","apellidos":"Opositor","email":"user@opify.dam"}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void elAdminTambienPuedeEditarSuPerfil() throws Exception {
        editarPerfil(token("admin", "admin1234"), """
                {"nombre":"Ana María","apellidos":"Admin","email":"admin@opify.dam"}
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Ana María"));
    }

    // ---------- DELETE /auth/me ----------

    @Test
    void darseDeBajaDesactivaLaCuentaYCierraElAcceso() throws Exception {
        String token = token("user", "user1234");

        darseDeBaja(token).andExpect(status().isNoContent());

        // Soft delete: la fila sigue, pero desactivada.
        assertThat(usuario("user").isActivo()).isFalse();
        // El token que ya tenía deja de valer y no puede volver a entrar.
        mvc.perform(get("/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isUnauthorized());
        login("user", "user1234").andExpect(status().isUnauthorized());
    }

    @Test
    void elAdminNoPuedeDarseDeBaja() throws Exception {
        darseDeBaja(token("admin", "admin1234"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.type").value("https://opify.dam/errores/sin-permiso"));

        assertThat(usuario("admin").isActivo()).isTrue();
    }

    @Test
    void darseDeBajaSinTokenDa401() throws Exception {
        mvc.perform(delete("/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    // ---------- Ayudas ----------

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

    private ResultActions editarPerfil(String token, String json) throws Exception {
        return mvc.perform(put("/auth/me")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private ResultActions darseDeBaja(String token) throws Exception {
        return mvc.perform(delete("/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
    }

    private Usuario usuario(String username) {
        return usuarioRepository.findByUsername(username).orElseThrow();
    }
}
