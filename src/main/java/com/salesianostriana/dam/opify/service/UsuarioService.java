package com.salesianostriana.dam.opify.service;

import com.salesianostriana.dam.opify.dto.common.PageResponse;
import com.salesianostriana.dam.opify.dto.usuario.UsuarioRequest;
import com.salesianostriana.dam.opify.dto.usuario.UsuarioResponse;
import com.salesianostriana.dam.opify.error.ConflictoException;
import com.salesianostriana.dam.opify.error.EntidadNoEncontradaException;
import com.salesianostriana.dam.opify.error.PeticionIncorrectaException;
import com.salesianostriana.dam.opify.model.Rol;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.repository.FavoritoRepository;
import com.salesianostriana.dam.opify.repository.RealizacionRepository;
import com.salesianostriana.dam.opify.repository.TestRepository;
import com.salesianostriana.dam.opify.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Gestión de usuarios por el ADMIN (A14–A17). */
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RealizacionRepository realizacionRepository;
    private final FavoritoRepository favoritoRepository;
    private final TestRepository testRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioActual usuarioActual;

    /** A14: listado con búsqueda (sin distinguir mayúsculas ni tildes) y filtro por rol. */
    @Transactional(readOnly = true)
    public PageResponse<UsuarioResponse> findAll(String q, Rol rol, Pageable pageable) {
        String texto = q == null ? "" : q.strip();
        return PageResponse.of(usuarioRepository.buscar(texto, rol, pageable), UsuarioResponse::of);
    }

    /** A15 */
    @Transactional(readOnly = true)
    public UsuarioResponse findById(Long id) {
        return UsuarioResponse.of(buscar(id));
    }

    private Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new EntidadNoEncontradaException("usuario", id));
    }

}