package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.test.TestDetalleResponse;
import com.salesianostriana.dam.opify.dto.test.TestResumenResponse;
import com.salesianostriana.dam.opify.error.EntidadNoEncontradaException;
import com.salesianostriana.dam.opify.model.Test;
import com.salesianostriana.dam.opify.repository.TestRepository;
import com.salesianostriana.dam.opify.repository.TestSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ojo: tenemos spring.jpa.open-in-view=false. Eso significa que las colecciones
 * LAZY solo se pueden recorrer DENTRO de un método @Transactional. Por eso el
 * mapeo a DTO se hace aquí, en el servicio, y no en el controlador.
 *
 * TODO (cuando exista el login): un USER solo debe ver los tests publicados
 * (testRepository.findByPublicadoTrue) y recibir 404 en la ficha de uno sin publicar.
 */
@Service
@RequiredArgsConstructor
public class TestService {

    private final TestRepository testRepository;

    @Transactional(readOnly = true)
    public PageResponse<TestResumenResponse> findAll(String q, Long etiquetaId, Pageable pageable) {
        Specification<Test> filtros = Specification.allOf(
                TestSpecifications.conTexto(q),
                TestSpecifications.conEtiqueta(etiquetaId));
        return PageResponse.of(testRepository.findAll(filtros, pageable), TestResumenResponse::of);
    }

    @Transactional(readOnly = true)
    public TestDetalleResponse findById(Long id) {
        return testRepository.findDetalleById(id)
                .map(TestDetalleResponse::of)
                .orElseThrow(() -> new EntidadNoEncontradaException("test", id));
    }
}
