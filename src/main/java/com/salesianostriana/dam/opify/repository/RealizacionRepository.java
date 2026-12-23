package com.salesianostriana.dam.opify.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.salesianostriana.dam.opify.dto.estadisticas.AdminResumenResponse.RealizacionesDia;
import com.salesianostriana.dam.opify.dto.estadisticas.AdminResumenResponse.TestMasRealizado;
import com.salesianostriana.dam.opify.model.EstadoRealizacion;
import com.salesianostriana.dam.opify.model.Realizacion;

import java.time.LocalDateTime;
import java.util.List;

public interface RealizacionRepository extends JpaRepository<Realizacion, Long> {

    @EntityGraph("Realizacion.resumen")
    Page<Realizacion> findByUsuarioId(Long usuarioId, Pageable pageable);

    @EntityGraph("Realizacion.resumen")
    Page<Realizacion> findAllBy(Pageable pageable);

    /** Listado de ADMIN filtrado por test (A12). */
    @EntityGraph("Realizacion.resumen")
    Page<Realizacion> findByTestId(Long testId, Pageable pageable);

    /** Listado de ADMIN filtrado por usuario y por test a la vez (A12). */
    @EntityGraph("Realizacion.resumen")
    Page<Realizacion> findByUsuarioIdAndTestId(Long usuarioId, Long testId, Pageable pageable);

    // ---- HU-13: panel de administración (A1) ----

    // Parcialmente con IA by David
    long countByFechaInicioGreaterThanEqual(LocalDateTime desde);

    /** null si no hay ninguna realización que cumpla el filtro. */
    // Parcialmente con IA by David
    @Query("select avg(r.nota) from Realizacion r where r.estado = :estado and r.fechaInicio >= :desde")
    Double notaMediaDesde(EstadoRealizacion estado, LocalDateTime desde);

    /** Solo devuelve los días con alguna realización: los huecos los rellena el service. */
    // Parcialmente con IA by David
    @Query("""
            select new com.salesianostriana.dam.opify.dto.estadisticas.AdminResumenResponse$RealizacionesDia(
                cast(r.fechaInicio as LocalDate), count(r))
            from Realizacion r
            where r.fechaInicio >= :desde
            group by cast(r.fechaInicio as LocalDate)
            """)
    List<RealizacionesDia> contarPorDiaDesde(LocalDateTime desde);

    /** Cuántos se devuelven lo decide el Pageable. A igualdad de total, primero el test más antiguo. */
    // Parcialmente con IA by David
    @Query("""
            select new com.salesianostriana.dam.opify.dto.estadisticas.AdminResumenResponse$TestMasRealizado(
                t.id, t.nombre, count(r))
            from Realizacion r join r.test t
            where r.fechaInicio >= :desde
            group by t.id, t.nombre
            order by count(r) desc, t.id asc
            """)
    List<TestMasRealizado> testsMasRealizadosDesde(LocalDateTime desde, Pageable pageable);

    boolean existsByTestId(Long testId);

    boolean existsByUsuarioId(Long usuarioId);
}
