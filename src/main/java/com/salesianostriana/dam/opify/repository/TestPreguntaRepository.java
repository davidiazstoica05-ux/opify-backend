package com.salesianostriana.dam.opify.repository;

import com.salesianostriana.dam.opify.model.TestPregunta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TestPreguntaRepository extends JpaRepository<TestPregunta, Long> {

    boolean existsByPreguntaId(Long preguntaId);
}
