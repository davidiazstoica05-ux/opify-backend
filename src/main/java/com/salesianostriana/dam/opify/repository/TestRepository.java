package com.salesianostriana.dam.opify.repository;

import com.salesianostriana.dam.opify.model.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface TestRepository extends JpaRepository<Test, Long> {

    long countByPublicadoTrue();

    /**
     * Catálogo (U2) y listado del admin (A2) con sus filtros.
     *  - texto: en el nombre o la descripción, sin distinguir mayúsculas ni tildes
     *    ("constitucion" encuentra "Constitución"). translate vale en H2 y PostgreSQL.
     *    Vacío = sin filtro.
     *  - etiquetaId: null = sin filtro. Con exists y no con join, para no repetir tests.
     *  - soloPublicados: true para USER, false para ADMIN.
     */
    @Query("""
            select t from Test t
            where (:soloPublicados = false or t.publicado = true)
              and (translate(lower(t.nombre), 'áéíóúàèìòùü', 'aeiouaeiouu')
                       like concat('%', translate(lower(:texto), 'áéíóúàèìòùü', 'aeiouaeiouu'), '%')
                   or translate(lower(coalesce(t.descripcion, '')), 'áéíóúàèìòùü', 'aeiouaeiouu')
                       like concat('%', translate(lower(:texto), 'áéíóúàèìòùü', 'aeiouaeiouu'), '%'))
              and (:etiquetaId is null or exists (select e from t.etiquetas e where e.id = :etiquetaId))
            """)
    Page<Test> buscar(String texto, Long etiquetaId, boolean soloPublicados, Pageable pageable);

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
