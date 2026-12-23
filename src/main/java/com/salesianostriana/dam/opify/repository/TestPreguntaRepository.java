package com.salesianostriana.dam.opify.repository;

import com.salesianostriana.dam.opify.model.TestPregunta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public interface TestPreguntaRepository extends JpaRepository<TestPregunta, Long> {

    boolean existsByPreguntaId(Long preguntaId);

    /** En cuántos tests está una pregunta (vecesUsada de la ficha, #37). */
    // Parcialmente con IA by David
    long countByPreguntaId(Long preguntaId);

    /** [preguntaId, nº de tests] de esas preguntas. Las que no están en ningún test no salen. */
    // Parcialmente con IA by David
    @Query("select tp.pregunta.id, count(tp) from TestPregunta tp where tp.pregunta.id in :preguntaIds group by tp.pregunta.id")
    List<Object[]> contarUsos(Collection<Long> preguntaIds);

    /** Lo mismo como mapa preguntaId -> usos: una sola consulta por página del banco (#37). */
    // Parcialmente con IA by David
    default Map<Long, Long> usosPorPregunta(Collection<Long> preguntaIds) {
        return contarUsos(preguntaIds).stream()
                .collect(Collectors.toMap(fila -> (Long) fila[0], fila -> (Long) fila[1]));
    }
}
