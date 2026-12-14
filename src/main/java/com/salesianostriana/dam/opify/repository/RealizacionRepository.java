package com.salesianostriana.dam.opify.repository;

import com.salesianostriana.dam.opify.model.Realizacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RealizacionRepository extends JpaRepository<Realizacion, Long> {

    @EntityGraph("Realizacion.resumen")
    Page<Realizacion> findByUsuarioId(Long usuarioId, Pageable pageable);

    @EntityGraph("Realizacion.resumen")
    Page<Realizacion> findAllBy(Pageable pageable);

    boolean existsByTestId(Long testId);
}
