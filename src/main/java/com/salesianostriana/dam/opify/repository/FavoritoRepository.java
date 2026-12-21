package com.salesianostriana.dam.opify.repository;

import com.salesianostriana.dam.opify.model.Favorito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;

public interface FavoritoRepository extends JpaRepository<Favorito, Long> {

    @EntityGraph(attributePaths = "test")
    Page<Favorito> findByUsuarioId(Long usuarioId, Pageable pageable);

    Optional<Favorito> findByUsuarioIdAndTestId(Long usuarioId, Long testId);

    boolean existsByUsuarioIdAndTestId(Long usuarioId, Long testId);

    /** Al borrar un usuario, sus favoritos sobran. */
    void deleteByUsuarioId(Long usuarioId);

    /** Al borrar un test, sus favoritos sobran (no son historial). */
    void deleteByTestId(Long testId);

    /** De esos tests, los que el usuario tiene en favoritos (una sola consulta por página). */
    @Query("select f.test.id from Favorito f where f.usuario.id = :usuarioId and f.test.id in :testIds")
    Set<Long> findTestIdsFavoritos(Long usuarioId, Collection<Long> testIds);
}
