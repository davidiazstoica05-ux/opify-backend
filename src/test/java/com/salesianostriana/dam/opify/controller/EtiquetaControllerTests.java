package com.salesianostriana.dam.opify.controller;

import com.salesianostriana.dam.opify.model.Etiqueta;
import com.salesianostriana.dam.opify.repository.EtiquetaRepository;
import com.salesianostriana.dam.opify.repository.PreguntaRepository;
import com.salesianostriana.dam.opify.repository.TestRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class EtiquetaControllerTests {

    @Autowired
    private WebApplicationContext context;
    @Autowired
    private EtiquetaRepository etiquetaRepository;
    @Autowired
    private TestRepository testRepository;
    @Autowired
    private PreguntaRepository preguntaRepository;

    /** En el DataSeed, «Fácil» está en un test y en varias preguntas. */
    @Test
    void borrarUnaEtiquetaEnUsoNoBorraSusTestsNiPreguntas() throws Exception {
        Etiqueta facil = etiquetaRepository.findByNombreIgnoreCase("Fácil").orElseThrow();
        assertThat(facil.getTests()).isNotEmpty();
        long tests = testRepository.count();
        long preguntas = preguntaRepository.count();

        MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build()
                .perform(delete("/etiquetas/" + facil.getId()).with(user("admin").roles("ADMIN")))
                .andExpect(status().isNoContent());
        etiquetaRepository.flush(); // lanza ya el SQL: aquí fallaría la clave ajena

        assertThat(etiquetaRepository.existsById(facil.getId())).isFalse();
        assertThat(testRepository.count()).isEqualTo(tests);
        assertThat(preguntaRepository.count()).isEqualTo(preguntas);
    }
}
