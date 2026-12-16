package com.salesianostriana.dam.opify.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.salesianostriana.dam.opify.model.Realizacion;

public interface RealizacionRepository extends JpaRepository<Realizacion, Long> {

    @EntityGraph("Realizacion.resumen")
    Page<Realizacion> findByUsuarioId(Long usuarioId, Pageable pageable);

    @EntityGraph("Realizacion.resumen")
    Page<Realizacion> findByUsuarioIdAndTestId(Long usuarioId, Long testId, Pageable pageable);

    @EntityGraph("Realizacion.resumen")
    Page<Realizacion> findByTestId(Long testId, Pageable pageable);

    @EntityGraph("Realizacion.resumen")
    Page<Realizacion> findAllBy(Pageable pageable);

    /** Listado de ADMIN filtrado por test (A12). */
    @EntityGraph("Realizacion.resumen")
    Page<Realizacion> findByTestId(Long testId, Pageable pageable);

    /** Listado de ADMIN filtrado por usuario y por test a la vez (A12). */
    @EntityGraph("Realizacion.resumen")
    Page<Realizacion> findByUsuarioIdAndTestId(Long usuarioId, Long testId, Pageable pageable);

    boolean existsByTestId(Long testId);
}
