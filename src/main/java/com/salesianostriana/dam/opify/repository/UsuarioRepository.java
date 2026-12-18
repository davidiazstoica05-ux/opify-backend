package com.salesianostriana.dam.opify.repository;

import com.salesianostriana.dam.opify.model.Rol;
import com.salesianostriana.dam.opify.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByUsername(String username);

    /** El admin más antiguo: lo usan las cargas de "prod" (issue #30). */
    Optional<Usuario> findFirstByRolOrderByIdAsc(Rol rol);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    /** ¿Lo usa OTRO usuario? Al editar el perfil, el email propio no cuenta como repetido. */
    boolean existsByEmailAndIdNot(String email, Long id);

    // ---- HU-13: panel de administración (A1) ----

    long countByFechaAltaGreaterThanEqual(LocalDateTime desde);

    List<Usuario> findTop3ByOrderByFechaAltaDescIdDesc();
}
