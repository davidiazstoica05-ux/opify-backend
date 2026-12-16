package com.salesianostriana.dam.opify.repository;

import com.salesianostriana.dam.opify.model.RespuestaUsuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RespuestaUsuarioRepository extends JpaRepository<RespuestaUsuario, Long> {


    boolean existsByPreguntaId(Long preguntaId);

}
