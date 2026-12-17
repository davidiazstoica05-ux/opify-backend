package com.salesianostriana.dam.opify.repository;

import com.salesianostriana.dam.opify.model.Test;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TestRepository extends JpaRepository<Test, Long>, JpaSpecificationExecutor<Test> {

    long countByPublicadoTrue();

    /**
     * Carga de una vez las etiquetas de los tests de una página. Va aparte de la consulta
     * paginada porque un fetch de colección con paginación se pagina en memoria.
     */
    @EntityGraph(attributePaths = "etiquetas")
    List<Test> findConEtiquetasByIdIn(Collection<Long> ids);

    /** Ficha del test con etiquetas y preguntas en una sola consulta. */
    @EntityGraph("Test.detalle")
    @Query("select t from Test t where t.id = :id")
    Optional<Test> findDetalleById(Long id);
}
