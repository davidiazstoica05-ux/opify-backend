package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.etiqueta.EtiquetaResponse;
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
}
