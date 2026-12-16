package com.salesianostriana.dam.opify.repository;

import com.salesianostriana.dam.opify.model.Test;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface TestRepository extends JpaRepository<Test, Long>, JpaSpecificationExecutor<Test> {

    long countByPublicadoTrue();

    /** Ficha del test con etiquetas y preguntas en una sola consulta. */
    @EntityGraph("Test.detalle")
    @Query("select t from Test t where t.id = :id")
    Optional<Test> findDetalleById(Long id);
}
