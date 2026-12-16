package com.salesianostriana.dam.opify.repository;

import com.salesianostriana.dam.opify.model.Test;
import org.springframework.data.jpa.domain.Specification;

/** Filtros del catálogo. Si el parámetro no viene, no restringen nada. */
public final class TestSpecifications {

    private TestSpecifications() {
    }

    /** Texto contenido en el nombre o la descripción, sin distinguir mayúsculas. */
    public static Specification<Test> conTexto(String q) {
        if (q == null || q.isBlank()) {
            return Specification.unrestricted();
        }
        String patron = "%" + q.trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("nombre")), patron),
                cb.like(cb.lower(root.get("descripcion")), patron));
    }

    public static Specification<Test> publicado() {
        return (root, query, cb) -> cb.isTrue(root.get("publicado"));
    }

    public static Specification<Test> conEtiqueta(Long etiquetaId) {
        if (etiquetaId == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.equal(root.join("etiquetas").get("id"), etiquetaId);
    }
}
