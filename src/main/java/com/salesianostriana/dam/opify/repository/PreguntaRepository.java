package com.salesianostriana.dam.opify.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import com.salesianostriana.dam.opify.model.Pregunta;

/**
 * #37: JpaSpecificationExecutor da findAll(Specification, Pageable) para la búsqueda
 * avanzada del banco (los filtros están en PreguntaSpecs).
 */
public interface PreguntaRepository extends JpaRepository<Pregunta, Long>, JpaSpecificationExecutor<Pregunta> {

    @EntityGraph("Pregunta.conOpciones")
    @Query("select p from Pregunta p where p.id = :id")
    Optional<Pregunta> findConOpcionesById(Long id);

    /** Para no borrar una etiqueta que usa alguna pregunta (daría 500 por la clave ajena). */
    boolean existsByEtiquetasId(Long etiquetaId);
}
