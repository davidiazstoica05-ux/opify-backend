package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.test.TestDetalleResponse;
import com.salesianostriana.dam.opify.dto.test.TestResumenResponse;
import com.salesianostriana.dam.opify.error.EntidadNoEncontradaException;
import com.salesianostriana.dam.opify.model.Rol;
import com.salesianostriana.dam.opify.model.Test;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.repository.FavoritoRepository;
import com.salesianostriana.dam.opify.repository.TestRepository;
import com.salesianostriana.dam.opify.repository.TestSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

/**
 * Ojo: tenemos spring.jpa.open-in-view=false. Eso significa que las colecciones
 * LAZY solo se pueden recorrer DENTRO de un método @Transactional. Por eso el
 * mapeo a DTO se hace aquí, en el servicio, y no en el controlador.
 */
@Service
@RequiredArgsConstructor
public class TestService {

    private final TestRepository testRepository;
    private final FavoritoRepository favoritoRepository;
    private final UsuarioActual usuarioActual;

    @Transactional(readOnly = true)
    public PageResponse<TestResumenResponse> findAll(String q, Long etiquetaId, Pageable pageable) {
        Usuario usuario = usuarioActual.get();
        Specification<Test> filtros = Specification.allOf(
                TestSpecifications.conTexto(q),
                TestSpecifications.conEtiqueta(etiquetaId),
                esAdmin(usuario) ? Specification.unrestricted() : TestSpecifications.publicado());
        Page<Test> pagina = testRepository.findAll(filtros, pageable);
        List<Long> ids = pagina.map(Test::getId).getContent();
        // Inicializa las etiquetas de esas mismas entidades (misma transacción): sin N+1
        testRepository.findConEtiquetasByIdIn(ids);
        // Los favoritos de la página en una consulta, no una por tarjeta
        Set<Long> favoritos = favoritoRepository.findTestIdsFavoritos(usuario.getId(), ids);
        return PageResponse.of(pagina, t -> TestResumenResponse.of(t, favoritos.contains(t.getId())));
    }

    @Transactional(readOnly = true)
    public TestDetalleResponse findById(Long id) {
        Usuario usuario = usuarioActual.get();
        boolean admin = esAdmin(usuario);
        boolean favorito = favoritoRepository.existsByUsuarioIdAndTestId(usuario.getId(), id);
        return testRepository.findDetalleById(id)
                // 404 y no 403: un USER no debe saber que el borrador existe
                .filter(t -> admin || t.isPublicado())
                .map(t -> TestDetalleResponse.of(t, favorito))
                .orElseThrow(() -> new EntidadNoEncontradaException("test", id));
    }

    private boolean esAdmin(Usuario usuario) {
        return usuario.getRol() == Rol.ADMIN;
    }
}
