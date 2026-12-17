package com.salesianostriana.dam.opify.repository;

import com.salesianostriana.dam.opify.model.Etiqueta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface EtiquetaRepository extends JpaRepository<Etiqueta, Long> {

    @Query("""
            select count(e) from Etiqueta e
            where translate(lower(e.nombre), 'áéíóúàèìòùü', 'aeiouaeiouu')
                  = translate(lower(:nombre), 'áéíóúàèìòùü', 'aeiouaeiouu')
              and (:id is null or e.id <> :id)
            """)
    long contarConNombre(String nombre, Long id);
}
