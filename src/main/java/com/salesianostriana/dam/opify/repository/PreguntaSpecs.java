package com.salesianostriana.dam.opify.repository;

import com.salesianostriana.dam.opify.dto.pregunta.PreguntaFiltro;
import com.salesianostriana.dam.opify.model.EstadoPregunta;
import com.salesianostriana.dam.opify.model.Etiqueta;
import com.salesianostriana.dam.opify.model.Opcion;
import com.salesianostriana.dam.opify.model.Pregunta;
import com.salesianostriana.dam.opify.model.Tema;
import com.salesianostriana.dam.opify.model.TestPregunta;
import com.salesianostriana.dam.opify.model.TipoPregunta;
import jakarta.persistence.criteria.*;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Búsqueda avanzada del banco de preguntas (#37).
 *
 * Una Specification por filtro: cada una añade su condición SOLO si el parámetro viene;
 * si no, devuelve unrestricted() (sin condición). Así se combinan todas con allOf
 * sin escribir una consulta por cada combinación posible.
 *
 * Todo lo que depende de otras tablas (etiquetas, opciones correctas, usos en tests) va con
 * subconsultas (EXISTS o COUNT correlacionado) y no con JOIN: un JOIN repetiría la pregunta
 * una vez por fila relacionada y rompería el total de la paginación.
 */
// Parcialmente con IA by David
public final class PreguntaSpecs {

    private static final String CON_TILDE = "áéíóúàèìòùü";
    private static final String SIN_TILDE = "aeiouaeiouu";

    private PreguntaSpecs() {
    }

    /** Todos los filtros juntos. El orden va aparte, en {@link #ordenadoPor(Sort)}. */
    public static Specification<Pregunta> filtrar(PreguntaFiltro f) {
        return Specification.allOf(
                texto(f.texto()),
                tema(f.tema()),
                etiquetas(f.etiquetas()),
                tipo(f.tipo()),
                estado(f.estado()),
                minUsos(f.minUsos()),
                desde(f.desde()),
                hasta(f.hasta()));
    }

    /** Enunciado que contiene el texto, sin distinguir mayúsculas ni tildes (translate vale en H2 y PostgreSQL). */
    static Specification<Pregunta> texto(String texto) {
        if (texto == null || texto.isBlank()) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.like(
                sinTildes(cb, root.get("enunciado")),
                cb.concat(cb.concat("%", sinTildes(cb, cb.literal(texto.trim()))), "%"));
    }

    static Specification<Pregunta> tema(Tema tema) {
        if (tema == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.equal(root.get("tema"), tema);
    }

    /** Tiene ALGUNA de las etiquetas (OR). Con EXISTS, así una pregunta con dos de ellas no sale dos veces. */
    static Specification<Pregunta> etiquetas(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> {
            Subquery<Long> sub = query.subquery(Long.class);
            Root<Pregunta> p = sub.correlate(root);
            Join<Pregunta, Etiqueta> e = p.join("etiquetas");
            sub.select(e.get("id")).where(e.get("id").in(ids));
            return cb.exists(sub);
        };
    }

    /** Única = 1 opción correcta; múltiple = más de 1. Se cuenta en la consulta: el tipo no se guarda. */
    static Specification<Pregunta> tipo(TipoPregunta tipo) {
        if (tipo == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> {
            Subquery<Long> correctas = query.subquery(Long.class);
            Root<Opcion> o = correctas.from(Opcion.class);
            correctas.select(cb.count(o))
                    .where(cb.equal(o.get("pregunta"), root), cb.isTrue(o.get("correcta")));
            return tipo == TipoPregunta.UNICA
                    ? cb.equal(correctas, 1L)
                    : cb.greaterThan(correctas, 1L);
        };
    }

    /** Usada = está en algún test; huérfana = en ninguno. */
    static Specification<Pregunta> estado(EstadoPregunta estado) {
        if (estado == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> {
            Subquery<Long> sub = query.subquery(Long.class);
            Root<TestPregunta> tp = sub.from(TestPregunta.class);
            sub.select(tp.get("id")).where(cb.equal(tp.get("pregunta"), root));
            return estado == EstadoPregunta.USADA ? cb.exists(sub) : cb.not(cb.exists(sub));
        };
    }

    /** Está en N tests o más. minUsos = 0 no filtra nada. */
    static Specification<Pregunta> minUsos(Integer minUsos) {
        if (minUsos == null || minUsos <= 0) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.greaterThanOrEqualTo(vecesUsada(root, query, cb), minUsos.longValue());
    }

    /** Actualizada desde ese día, incluido (desde las 00:00). */
    static Specification<Pregunta> desde(LocalDate desde) {
        if (desde == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("fechaActualizacion"), desde.atStartOfDay());
    }

    /** Actualizada hasta ese día, incluido: antes de las 00:00 del día siguiente. */
    static Specification<Pregunta> hasta(LocalDate hasta) {
        if (hasta == null) {
            return Specification.unrestricted();
        }
        return (root, query, cb) -> cb.lessThan(root.get("fechaActualizacion"), hasta.plusDays(1).atStartOfDay());
    }

    /**
     * El orden también va en la consulta, no en memoria, porque vecesUsada y el número
     * de tema no son columnas: vecesUsada es una subconsulta COUNT y el tema se ordena
     * por su número (por el nombre a secas, TEMA_10 iría antes que TEMA_2).
     * Siempre desempata por id para que la paginación sea estable.
     *
     * Los campos ya vienen validados por el servicio (lista blanca).
     */
    public static Specification<Pregunta> ordenadoPor(Sort sort) {
        return (root, query, cb) -> {
            // La consulta del total (count) no necesita orden
            if (!Long.class.equals(query.getResultType())) {
                List<Order> orden = new ArrayList<>();
                for (Sort.Order o : sort) {
                    List<Expression<?>> campos = switch (o.getProperty()) {
                        case "vecesUsada" -> List.of(vecesUsada(root, query, cb));
                        // Por número: primero los de nombre más corto (TEMA_1..TEMA_9) y luego el
                        // nombre. Vale hasta TEMA_99, sin parámetros y en cualquier BD. (Un CASE con
                        // los números lo ordenaba H2 como texto: 1, 10, 2...)
                        case "tema" -> List.of(cb.length(root.get("tema").as(String.class)), root.get("tema"));
                        default -> List.of(root.get(o.getProperty()));
                    };
                    campos.forEach(c -> orden.add(o.isAscending() ? cb.asc(c) : cb.desc(c)));
                }
                orden.add(cb.desc(root.get("id")));
                query.orderBy(orden);
            }
            return null; // no filtra nada
        };
    }

    /** Nº de TestPregunta de la pregunta: subconsulta correlacionada, sin JOIN ni GROUP BY. */
    private static Subquery<Long> vecesUsada(Root<Pregunta> root, CriteriaQuery<?> query, CriteriaBuilder cb) {
        Subquery<Long> sub = query.subquery(Long.class);
        Root<TestPregunta> tp = sub.from(TestPregunta.class);
        return sub.select(cb.count(tp)).where(cb.equal(tp.get("pregunta"), root));
    }

    private static Expression<String> sinTildes(CriteriaBuilder cb, Expression<String> valor) {
        return cb.function("translate", String.class, cb.lower(valor), cb.literal(CON_TILDE), cb.literal(SIN_TILDE));
    }
}
