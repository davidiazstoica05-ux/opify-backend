package com.salesianostriana.dam.opify.repository;

import java.util.List;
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
// Parcialmente con IA by David
public interface PreguntaRepository extends JpaRepository<Pregunta, Long>, JpaSpecificationExecutor<Pregunta> {

    @EntityGraph("Pregunta.conOpciones")
    @Query("select p from Pregunta p where p.id = :id")
    Optional<Pregunta> findConOpcionesById(Long id);

    /** Para quitar una etiqueta de sus preguntas antes de borrarla. */
    List<Pregunta> findByEtiquetasId(Long etiquetaId);
}
