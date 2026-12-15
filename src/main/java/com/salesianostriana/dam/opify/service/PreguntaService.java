package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.pregunta.PreguntaResponse;
import com.salesianostriana.dam.opify.error.EntidadNoEncontradaException;
import com.salesianostriana.dam.opify.model.Pregunta;
import com.salesianostriana.dam.opify.repository.PreguntaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;



@Service
@RequiredArgsConstructor
public class PreguntaService {

    private final PreguntaRepository preguntaRepository;


    @Transactional(readOnly = true)
    public PageResponse<PreguntaResponse> obtenerPreguntaTexto(String texto, Pageable pageable){
        Page<Pregunta> resultado;
        if ( texto==null || texto.isBlank()){
            resultado = preguntaRepository.findAll(pageable);

        } else{
            resultado = preguntaRepository.findByEnunciadoContainingIgnoreCase(texto,pageable);
        }

        return PageResponse.of(resultado,p -> PreguntaResponse.of(p));

    }

    private Pregunta buscarPorId(Long id){

        return preguntaRepository.findConOpcionesById(id)
                .orElseThrow(() -> new EntidadNoEncontradaException("pregunta", id));

    }

    @Transactional(readOnly = true)
    public PreguntaResponse obtenerPorId(Long id){

        return PreguntaResponse.of(buscarPorId(id));
    }


}
