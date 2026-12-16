package com.salesianostriana.dam.opify.repository;

import com.salesianostriana.dam.opify.model.Pregunta;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.domain.Pageable;
import java.util.Optional;

public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {

    @EntityGraph("Pregunta.conOpciones")
    @Query("select p from Pregunta p where p.id = :id")
    Optional<Pregunta> findConOpcionesById(Long id);


    // translate quita las tildes en los dos lados: "andalucia" encuentra "Andalucía" (vale en H2 y PostgreSQL)
    @Query("""
            select p from Pregunta p
            where function('translate' as String, lower(p.enunciado), 'áéíóúü', 'aeiouu')
                  like concat('%', function('translate' as String, lower(:texto), 'áéíóúü', 'aeiouu'), '%')
            """)
    Page<Pregunta> buscarPorEnunciado(String texto, Pageable pageable);
}
