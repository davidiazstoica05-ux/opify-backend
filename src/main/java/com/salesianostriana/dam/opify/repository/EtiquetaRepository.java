package com.salesianostriana.dam.opify.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.salesianostriana.dam.opify.model.Etiqueta;


public interface EtiquetaRepository extends JpaRepository<Etiqueta, Long> {

    @Query("""
            select count(e) from Etiqueta e
            where translate(lower(e.nombre), 'áéíóúàèìòùü', 'aeiouaeiouu')
                  = translate(lower(:nombre), 'áéíóúàèìòùü', 'aeiouaeiouu')
              and (:id is null or e.id <> :id)
            """)
    long contarConNombre(String nombre, Long id);
    

    //En realidad esta linea sobra un poco porque la linea de arriba ya podría valer 
    //para todo, pero no quiero tocar el codigo de nadie
    Optional<Etiqueta> findByNombreIgnoreCase(String nombre);
}
