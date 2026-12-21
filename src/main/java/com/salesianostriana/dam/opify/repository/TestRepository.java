package com.salesianostriana.dam.opify.repository;

import com.salesianostriana.dam.opify.model.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.jpa.repository.Modifying;

public interface TestRepository extends JpaRepository<Test, Long> {

    long countByPublicadoTrue();

    /**
     * Catálogo (U2) y listado del admin (A2) con sus filtros.
     *  - texto: en el nombre o la descripción, sin distinguir mayúsculas ni tildes
     *    ("constitucion" encuentra "Constitución"). translate vale en H2 y PostgreSQL.
     *    Vacío = sin filtro.
     *  - etiquetaId: null = sin filtro. Con exists y no con join, para no repetir tests.
     *  - publicado: null = todos (solo el ADMIN); true = publicados; false = borradores.
     *  - min/max: número de preguntas del filtro de tamaño (enum Tamano). null = sin filtro.
     */
    @Query("""
            select t from Test t
            where (:publicado is null or t.publicado = :publicado)
              and (translate(lower(t.nombre), 'áéíóúàèìòùü', 'aeiouaeiouu')
                       like concat('%', translate(lower(:texto), 'áéíóúàèìòùü', 'aeiouaeiouu'), '%')
                   or translate(lower(coalesce(t.descripcion, '')), 'áéíóúàèìòùü', 'aeiouaeiouu')
                       like concat('%', translate(lower(:texto), 'áéíóúàèìòùü', 'aeiouaeiouu'), '%'))
              and (:etiquetaId is null or exists (select e from t.etiquetas e where e.id = :etiquetaId))
              and (:min is null or size(t.preguntas) between :min and :max)
            """)
    Page<Test> buscar(String texto, Long etiquetaId, Boolean publicado,
                      Integer min, Integer max, Pageable pageable);

    /** [testId, veces que se ha hecho] de esos tests. Los que nunca se han hecho no salen. */
    @Query("select r.test.id, count(r) from Realizacion r where r.test.id in :testIds group by r.test.id")
    List<Object[]> contarRealizaciones(Collection<Long> testIds);

    /** Lo mismo como mapa testId -> total, en una sola consulta por página (columna "Realiz." de A2). */
    default Map<Long, Long> realizacionesPorTest(Collection<Long> testIds) {
        return contarRealizaciones(testIds).stream()
                .collect(Collectors.toMap(fila -> (Long) fila[0], fila -> (Long) fila[1]));
    }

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

    /** Al borrar un usuario, los tests que creó se quedan sin autor (creadoPor admite null). */
    @Modifying
    @Query("update Test t set t.creadoPor = null where t.creadoPor.id = :usuarioId")
    void quitarAutor(Long usuarioId);
}
