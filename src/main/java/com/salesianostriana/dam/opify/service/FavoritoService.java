package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.favorito.FavoritoResponse;
import com.salesianostriana.dam.opify.error.EntidadNoEncontradaException;
import com.salesianostriana.dam.opify.model.Favorito;
import com.salesianostriana.dam.opify.model.Test;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.repository.FavoritoRepository;
import com.salesianostriana.dam.opify.repository.TestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/** Favoritos del usuario actual (U11, y el corazón de U2/U3). */
@Service
@RequiredArgsConstructor
public class FavoritoService {

    private final FavoritoRepository favoritoRepository;
    private final TestRepository testRepository;
    private final UsuarioActual usuarioActual;

    /** U11: mis favoritos. El mapeo a DTO va dentro de la transacción (open-in-view=false). */
    @Transactional(readOnly = true)
    public PageResponse<FavoritoResponse> findMios(Pageable pageable) {
        Long usuarioId = usuarioActual.get().getId();
        Page<Favorito> pagina = favoritoRepository.findByUsuarioId(usuarioId, pageable);
        Map<Long, Long> realizaciones = testRepository.realizacionesPorTest(
                pagina.map(f -> f.getTest().getId()).getContent());
        return PageResponse.of(pagina,
                f -> FavoritoResponse.of(f, realizaciones.getOrDefault(f.getTest().getId(), 0L)));
    }

    /**
     * PUT idempotente: si ya era favorito no hace nada.
     * Solo tests publicados; uno sin publicar da 404, como en el catálogo.
     */
    @Transactional
    public void marcar(Long testId) {
        Usuario usuario = usuarioActual.get();
        if (favoritoRepository.existsByUsuarioIdAndTestId(usuario.getId(), testId)) {
            return;
        }
        Test test = testRepository.findById(testId)
                .filter(Test::isPublicado)
                .orElseThrow(() -> new EntidadNoEncontradaException("test", testId));
        favoritoRepository.save(Favorito.builder().usuario(usuario).test(test).build());
    }

    /** DELETE también idempotente: si no era favorito, 204 igualmente. */
    @Transactional
    public void desmarcar(Long testId) {
        favoritoRepository.findByUsuarioIdAndTestId(usuarioActual.get().getId(), testId)
                .ifPresent(favoritoRepository::delete);
    }
}
