package com.salesianostriana.dam.opify.repository;

import com.salesianostriana.dam.opify.model.Realizacion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.repository.Repository;

import java.util.List;

/**
 * HU-08: consultas de solo lectura para las estadísticas.
 *
 * Es un repositorio aparte (y no métodos nuevos en RealizacionRepository) para que cada HU
 * tenga sus propios ficheros y no nos pisemos al hacer merge.
 */
public interface EstadisticasRepository extends Repository<Realizacion, Long> {

    /**
     * Todas las realizaciones de un usuario, de cualquier estado. El grafo trae el test de cada
     * una en la misma consulta; las respuestas no se cargan (son perezosas y aquí no hacen falta).
     * El filtrado por fechas, estado y etiqueta se hace en el service, porque un usuario tiene
     * como mucho unos cientos de realizaciones.
     */
    @EntityGraph("Realizacion.resumen")
    List<Realizacion> findByUsuarioId(Long usuarioId);
}