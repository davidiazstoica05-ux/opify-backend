package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.etiqueta.EtiquetaRequest;
import com.salesianostriana.dam.opify.dto.etiqueta.EtiquetaResponse;
import com.salesianostriana.dam.opify.error.ConflictoException;
import com.salesianostriana.dam.opify.error.EntidadNoEncontradaException;
import com.salesianostriana.dam.opify.model.Etiqueta;
import com.salesianostriana.dam.opify.repository.EtiquetaRepository;
import com.salesianostriana.dam.opify.repository.PreguntaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EtiquetaService {

    private final EtiquetaRepository etiquetaRepository;
    private final PreguntaRepository preguntaRepository;

    @Transactional(readOnly = true)
    public List<EtiquetaResponse> findAll() {
        return etiquetaRepository.findAll(Sort.by("nombre")).stream()
                .map(EtiquetaResponse::of)
                .toList();
    }

    private Etiqueta buscarPorId(Long id) {
        return etiquetaRepository.findById(id)
                .orElseThrow(() -> new EntidadNoEncontradaException("etiqueta", id));
    }

    @Transactional
    public EtiquetaResponse crear(EtiquetaRequest request) {
        if (etiquetaRepository.contarConNombre(request.nombre(), null) > 0) {
            throw new ConflictoException("Ya existe una etiqueta con ese nombre");
        }

        Etiqueta etiqueta = Etiqueta.builder()
                .nombre(request.nombre())
                .color(request.color())
                .build();

        return EtiquetaResponse.of(etiquetaRepository.save(etiqueta));
    }

    @Transactional
    public EtiquetaResponse actualizar(Long id, EtiquetaRequest request) {
        Etiqueta etiqueta = buscarPorId(id);

        if (etiquetaRepository.contarConNombre(request.nombre(), id) > 0) {
            throw new ConflictoException("Ya existe una etiqueta con ese nombre");
        }

        // No hace falta save: la entidad está gestionada y los cambios se guardan al cerrar la transacción
        etiqueta.setNombre(request.nombre());
        etiqueta.setColor(request.color());

        return EtiquetaResponse.of(etiqueta);
    }

    @Transactional
    public void eliminar(Long id) {
        Etiqueta etiqueta = buscarPorId(id);

        // 409 en vez del 500 que daría la clave ajena de la tabla test_etiqueta
        if (!etiqueta.getTests().isEmpty()) {
            throw new ConflictoException("No se puede borrar una etiqueta que está en algún test");
        }

        // #37: lo mismo con la tabla pregunta_etiqueta
        if (preguntaRepository.existsByEtiquetasId(id)) {
            throw new ConflictoException("No se puede borrar una etiqueta que está en alguna pregunta");
        }

        etiquetaRepository.delete(etiqueta);
    }
}
