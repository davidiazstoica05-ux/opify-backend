package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.test.TestDetalleResponse;
import com.salesianostriana.dam.opify.dto.test.TestResumenResponse;
import com.salesianostriana.dam.opify.error.EntidadNoEncontradaException;
import com.salesianostriana.dam.opify.model.Rol;
import com.salesianostriana.dam.opify.model.Test;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.repository.TestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ojo: tenemos spring.jpa.open-in-view=false. Eso significa que las colecciones
 * LAZY solo se pueden recorrer DENTRO de un método @Transactional. Por eso el
 * mapeo a DTO se hace aquí, en el servicio, y no en el controlador.
 */
@Service
@RequiredArgsConstructor
public class TestService {

    private final TestRepository testRepository;

    @Transactional(readOnly = true)
    public PageResponse<TestResumenResponse> findAll(Usuario usuario, Pageable pageable) {
        Page<Test> page = usuario.getRol() == Rol.ADMIN
                ? testRepository.findAllBy(pageable)
                : testRepository.findByPublicadoTrue(pageable);
        return PageResponse.of(page, TestResumenResponse::of);
    }

    @Transactional(readOnly = true)
    public TestDetalleResponse findById(Usuario usuario, Long id) {
        Test test = testRepository.findDetalleById(id)
                // un USER no puede ver un test sin publicar: le decimos que no existe
                .filter(t -> t.isPublicado() || usuario.getRol() == Rol.ADMIN)
                .orElseThrow(() -> new EntidadNoEncontradaException("test", id));
        return TestDetalleResponse.of(test);
    }
}
