package com.salesianostriana.dam.opify.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.salesianostriana.dam.opify.model.Rol;
import com.salesianostriana.dam.opify.model.Usuario;
import com.salesianostriana.dam.opify.repository.UsuarioRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Arranque mínimo del perfil "prod" (issue #30): la BD empieza limpia, solo con el usuario admin.
 * Hace falta porque el registro siempre crea usuarios con rol USER.
 *
 * Idempotente: si ya hay algún ADMIN no hace nada. Los datos de ejemplo van aparte, en CargaDemo.
 */
@Slf4j
@Component
@Profile("prod")
@Order(1) // Antes que CargaDemo, que necesita que el admin ya exista
@RequiredArgsConstructor
public class CargaInicial implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    // Sin valor por defecto: si falta la variable, el back no arranca
    @Value("${ADMIN_PASSWORD}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (usuarioRepository.findFirstByRolOrderByIdAsc(Rol.ADMIN).isPresent()) {
            log.info("CargaInicial: ya hay un administrador, no se crea nada");
            return;
        }
        if (adminPassword.isBlank()) {
            throw new IllegalStateException("ADMIN_PASSWORD está vacía: no se puede crear el administrador");
        }

        usuarioRepository.save(Usuario.builder()
                .nombre("Administrador")
                .apellidos("Opify")
                .username("admin")
                .email("admin@opify.dam")
                .password(passwordEncoder.encode(adminPassword))
                .rol(Rol.ADMIN)
                .build());
        log.info("CargaInicial: creado el usuario admin");
    }
}
