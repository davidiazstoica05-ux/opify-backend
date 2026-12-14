package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.estadisticas.AdminResumenResponse;
import com.salesianostriana.dam.opify.repository.PreguntaRepository;
import com.salesianostriana.dam.opify.repository.RealizacionRepository;
import com.salesianostriana.dam.opify.repository.TestRepository;
import com.salesianostriana.dam.opify.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UsuarioRepository usuarioRepository;
    private final TestRepository testRepository;
    private final PreguntaRepository preguntaRepository;
    private final RealizacionRepository realizacionRepository;

    @Transactional(readOnly = true)
    public AdminResumenResponse resumen() {
        return new AdminResumenResponse(
                usuarioRepository.count(),
                testRepository.count(),
                testRepository.countByPublicadoTrue(),
                preguntaRepository.count(),
                realizacionRepository.count());
    }
}
