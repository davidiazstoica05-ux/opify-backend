package com.salesianostriana.dam.opify.repository;

import com.salesianostriana.dam.opify.model.Favorito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FavoritoRepository extends JpaRepository<Favorito, Long> {

    @EntityGraph(attributePaths = "test")
    Page<Favorito> findByUsuarioId(Long usuarioId, Pageable pageable);

    Optional<Favorito> findByUsuarioIdAndTestId(Long usuarioId, Long testId);

    boolean existsByUsuarioIdAndTestId(Long usuarioId, Long testId);
}
