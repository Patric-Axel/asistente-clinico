package com.asistenteclinico.common.config;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminInitializer {

    /*private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    public void init() {

        if (!userRepository.existsByEmail("recepcion@ejemplo.com")) {

            User user = new User();

            user.setEmail("recepcion@ejemplo.com");

            user.setPasswordHash(
                    passwordEncoder.encode("Admin123*"));

            user.setRole(Role.RECEPCIONISTA);

            userRepository.save(user);
        }
    }*/
}