package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.pregunta.OpcionRequest;
import com.salesianostriana.dam.opify.dto.pregunta.PreguntaRequest;
import com.salesianostriana.dam.opify.dto.pregunta.PreguntaResponse;
import com.salesianostriana.dam.opify.error.ConflictoException;
import com.salesianostriana.dam.opify.error.EntidadNoEncontradaException;
import com.salesianostriana.dam.opify.error.PeticionIncorrectaException;
import com.salesianostriana.dam.opify.model.Opcion;
import com.salesianostriana.dam.opify.model.Pregunta;
import com.salesianostriana.dam.opify.repository.PreguntaRepository;
import com.salesianostriana.dam.opify.repository.RespuestaUsuarioRepository;
import com.salesianostriana.dam.opify.repository.TestPreguntaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;



@Service
@RequiredArgsConstructor
public class PreguntaService {

    private final PreguntaRepository preguntaRepository;
    private final RespuestaUsuarioRepository respuestaUsuarioRepository;
    private final TestPreguntaRepository testPreguntaRepository;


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

    @Transactional
    public PreguntaResponse crear(PreguntaRequest request) {

        validarOpciones(request);

        Pregunta pregunta = Pregunta.builder()
                .enunciado(request.enunciado())
                .explicacion(request.explicacion())
                .build();


        for (OpcionRequest opcion : request.opciones()) {
            pregunta.addOpcion(Opcion.builder()
                    .texto(opcion.texto())
                    .correcta(opcion.correcta())
                    .build());
        }


        return PreguntaResponse.of(preguntaRepository.save(pregunta));
    }

    private void validarOpciones(PreguntaRequest request) {

        boolean hayCorrecta = request.opciones().stream().anyMatch(OpcionRequest::correcta);

        if (!hayCorrecta) {
            throw new PeticionIncorrectaException("La pregunta debe tener al menos una opción correcta");
        }
    }

    @Transactional
    public PreguntaResponse actualizar(Long id, PreguntaRequest request) {
        Pregunta pregunta = buscarPorId(id);

        if (respuestaUsuarioRepository.existsByPreguntaId(id)) {
            throw new ConflictoException("No se puede editar una pregunta que ya han contestado");
        }
        validarOpciones(request);


        pregunta.setEnunciado(request.enunciado());
        pregunta.setExplicacion(request.explicacion());


        pregunta.getOpciones().clear();
        for (OpcionRequest opcion : request.opciones()) {
            pregunta.addOpcion(Opcion.builder()
                    .texto(opcion.texto())
                    .correcta(opcion.correcta())
                    .build());
        }


        preguntaRepository.flush();

        return PreguntaResponse.of(pregunta);
    }

    @Transactional
    public void eliminar(Long id) {
        // Se busca primero para que un id inexistente dé 404 y no 409
        Pregunta pregunta = buscarPorId(id);

        // Se comprueba antes de borrar para devolver 409 en vez del 500 de la clave ajena
        if (testPreguntaRepository.existsByPreguntaId(id)) {
            throw new ConflictoException("No se puede borrar una pregunta que está en algún test");
        }

        if (respuestaUsuarioRepository.existsByPreguntaId(id)) {
            throw new ConflictoException("No se puede borrar una pregunta que ya han contestado");
        }

        // Las opciones se borran en cascada (CascadeType.ALL + orphanRemoval)
        preguntaRepository.delete(pregunta);
    }

}
