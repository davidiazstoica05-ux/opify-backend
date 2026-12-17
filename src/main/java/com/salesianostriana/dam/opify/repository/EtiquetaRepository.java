package com.salesianostriana.dam.opify.repository;

import com.salesianostriana.dam.opify.model.Etiqueta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EtiquetaRepository extends JpaRepository<Etiqueta, Long> {

    Optional<Etiqueta> findByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCase(String nombre);

    // Para editar: busca el nombre en las demás etiquetas, no en la que se está editando
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
