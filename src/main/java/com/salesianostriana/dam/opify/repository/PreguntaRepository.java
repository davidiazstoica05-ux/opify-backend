package com.salesianostriana.dam.opify.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.salesianostriana.dam.opify.model.Pregunta;

public interface PreguntaRepository extends JpaRepository<Pregunta, Long> {

    @EntityGraph("Pregunta.conOpciones")
    @Query("select p from Pregunta p where p.id = :id")
    Optional<Pregunta> findConOpcionesById(Long id);

    /** Busca por enunciado sin distinguir mayúsculas ni tildes (translate vale en H2 y PostgreSQL). */
    @Query("""
            select p from Pregunta p
            where translate(lower(p.enunciado), 'áéíóúàèìòùü', 'aeiouaeiouu')
                  like concat('%', translate(lower(:texto), 'áéíóúàèìòùü', 'aeiouaeiouu'), '%')
            """)
    Page<Pregunta> buscarPorEnunciadoSinAcento(String texto, Pageable pageable);
}
