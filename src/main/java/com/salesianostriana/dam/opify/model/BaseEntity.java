package com.salesianostriana.dam.opify.model;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.proxy.HibernateProxy;

import java.util.Objects;

/**
 * Superclase de todas las entidades: aporta el id y un equals/hashCode
 * que funciona bien con los proxies LAZY de Hibernate.
 *
 * ¿Por qué no usar @Data o @EqualsAndHashCode de Lombok en las entidades?
 * Porque comparan TODOS los campos, incluidas colecciones LAZY, y eso provoca
 * LazyInitializationException o bucles infinitos en relaciones bidireccionales.
 */
@MappedSuperclass
@Getter
@Setter
@NoArgsConstructor
@SuperBuilder
public abstract class BaseEntity {

    @Id
    @GeneratedValue
    private Long id;

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (o == null) return false;
        if (claseReal(this) != claseReal(o)) return false;
        BaseEntity otra = (BaseEntity) o;
        return id != null && Objects.equals(id, otra.getId());
    }

    @Override
    public final int hashCode() {
        return claseReal(this).hashCode();
    }

    private static Class<?> claseReal(Object o) {
        return o instanceof HibernateProxy hp
                ? hp.getHibernateLazyInitializer().getPersistentClass()
                : o.getClass();
    }
}
