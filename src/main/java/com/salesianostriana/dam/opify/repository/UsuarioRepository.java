package com.salesianostriana.dam.opify.repository;

import com.salesianostriana.dam.opify.model.Rol;
import com.salesianostriana.dam.opify.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.salesianostriana.dam.opify.model.Rol;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);

    /** El admin más antiguo: lo usan las cargas de "prod" (issue #30). */
    Optional<Usuario> findFirstByRolOrderByIdAsc(Rol rol);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    /** ¿Lo usa OTRO usuario? Al editar, el username propio no cuenta como repetido. */
    boolean existsByUsernameAndIdNot(String username, Long id);

        /**
     * A14: búsqueda en username, nombre, apellidos y email, sin distinguir mayúsculas
     * ni tildes (translate vale en H2 y PostgreSQL). Texto vacío = todos. rol null = todos.
     */
    @Query("""
            select u from Usuario u
            where (:rol is null or u.rol = :rol)
              and (translate(lower(u.username), 'áéíóúàèìòùü', 'aeiouaeiouu')
                       like concat('%', translate(lower(:texto), 'áéíóúàèìòùü', 'aeiouaeiouu'), '%')
                   or translate(lower(u.nombre), 'áéíóúàèìòùü', 'aeiouaeiouu')
                       like concat('%', translate(lower(:texto), 'áéíóúàèìòùü', 'aeiouaeiouu'), '%')
                   or translate(lower(coalesce(u.apellidos, '')), 'áéíóúàèìòùü', 'aeiouaeiouu')
                       like concat('%', translate(lower(:texto), 'áéíóúàèìòùü', 'aeiouaeiouu'), '%')
                   or lower(u.email) like concat('%', lower(:texto), '%'))
            """)
    Page<Usuario> buscar(String texto, Rol rol, Pageable pageable);

    /** ¿Lo usa OTRO usuario? Al editar el perfil, el email propio no cuenta como repetido. */
    boolean existsByEmailAndIdNot(String email, Long id);

    // ---- HU-13: panel de administración (A1) ----

    long countByFechaAltaGreaterThanEqual(LocalDateTime desde);

    List<Usuario> findTop3ByOrderByFechaAltaDescIdDesc();
}
