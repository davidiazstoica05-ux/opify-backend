package com.salesianostriana.dam.opify;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Arranca el contexto completo con el perfil dev (H2 + DataSeed).
 * Si alguna relación o consulta derivada está mal, este test falla.
 */
@SpringBootTest
class OpifyApplicationTests {

    @Test
    void contextLoads() {
    }
}
