package com.salesianostriana.dam.opify.controller;

import com.jayway.jsonpath.JsonPath;
import com.salesianostriana.dam.opify.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** HU-09: el username no se cambia nunca (es el sub del JWT) y es obligatorio al crear. */
@SpringBootTest
@Transactional
class UsuarioControllerTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @Test
    void editarIgnoraElUsername() throws Exception {
        Long id = usuarioRepository.findByUsername("lucia").orElseThrow().getId();

        mvc.perform(peticion(put("/usuarios/" + id), """
                        {"nombre":"Lucía","apellidos":"García","username":"otro",
                         "email":"lucia@opify.dam","rol":"USER","activo":true}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("lucia"));

        assertThat(usuarioRepository.findByUsername("lucia")).isPresent();
        assertThat(usuarioRepository.findByUsername("otro")).isEmpty();
    }

    @Test
    void crearSinUsernameDa400() throws Exception {
        mvc.perform(peticion(post("/usuarios"), """
                        {"nombre":"Ana","apellidos":"Ruiz","email":"ana@opify.dam",
                         "password":"ana12345","rol":"USER","activo":true}
                        """))
                .andExpect(status().isBadRequest());
    }

    // Petición del admin con su token y el JSON indicado
    private MockHttpServletRequestBuilder peticion(MockHttpServletRequestBuilder req, String json) throws Exception {
        String login = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"admin\",\"password\":\"admin1234\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return req.header(HttpHeaders.AUTHORIZATION, "Bearer " + JsonPath.read(login, "$.token"))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json);
    }
}
