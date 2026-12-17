package com.salesianostriana.dam.opify.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.Repository;

import com.salesianostriana.dam.opify.model.EstadoRealizacion;
import com.salesianostriana.dam.opify.model.Realizacion;

/**
 * HU-08: consultas de solo lectura para las estadísticas.
 *
 * Es un repositorio aparte (y no métodos nuevos en RealizacionRepository) para que cada HU
 * tenga sus propios ficheros y no nos pisemos al hacer merge.
 */
public interface EstadisticasRepository extends Repository<Realizacion, Long> {

    /**
     * Realizaciones de un usuario en un estado concreto. Cuántas y en qué orden lo decide el
     * Pageable (p. ej. las 10 últimas: PageRequest.of(0, 10, Sort.by(DESC, "fechaInicio"))).
     * El grafo trae el test de cada realización en la misma consulta.
     */
    @EntityGraph("Realizacion.resumen")
    List<Realizacion> findByUsuarioIdAndEstado(Long usuarioId, EstadoRealizacion estado, Pageable pageable);
}
