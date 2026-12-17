package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.etiqueta.EtiquetaRequest;
import com.salesianostriana.dam.opify.dto.etiqueta.EtiquetaResponse;
import com.salesianostriana.dam.opify.error.ConflictoException;
import com.salesianostriana.dam.opify.error.EntidadNoEncontradaException;
import com.salesianostriana.dam.opify.model.Etiqueta;
import com.salesianostriana.dam.opify.repository.EtiquetaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EtiquetaService {

    private final EtiquetaRepository etiquetaRepository;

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
        if (etiquetaRepository.existsByNombreIgnoreCase(request.nombre())) {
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

        if (etiquetaRepository.existsByNombreIgnoreCaseAndIdNot(request.nombre(), id)) {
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

        etiquetaRepository.delete(etiqueta);
    }
}
