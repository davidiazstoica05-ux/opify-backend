package com.salesianostriana.dam.opify.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.salesianostriana.dam.opify.model.RespuestaUsuario;

public interface RespuestaUsuarioRepository extends JpaRepository<RespuestaUsuario, Long> {


    boolean existsByPreguntaId(Long preguntaId);

}
