package com.example.supermarket.auth.config;

import com.example.supermarket.users.model.UserAccount;
import com.example.supermarket.users.repository.RoleRepository;
import com.example.supermarket.users.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@Profile("dev")
public class DevAdminBootstrap {
    @Bean
    CommandLineRunner adminSeed(UserRepository users, RoleRepository roles, PasswordEncoder encoder,
                                @Value("${ADMIN_EMAIL:}") String email, @Value("${ADMIN_PASSWORD:}") String password) {
        return args -> {
            if (email.isBlank() && password.isBlank()) return;
            if (email.isBlank() || password.length() < 8) throw new IllegalStateException("ADMIN_EMAIL y ADMIN_PASSWORD (mínimo 8 caracteres) son obligatorios juntos");
            String normalized = email.trim().toLowerCase(java.util.Locale.ROOT);
            var admin = roles.findByName("ADMIN").orElseThrow();
            var existing = users.findByEmail(normalized);
            if (existing.isPresent() && existing.get().getRoles().stream().noneMatch(role -> role.getName().equals("ADMIN")))
                throw new IllegalStateException("ADMIN_EMAIL pertenece a una cuenta sin rol ADMIN");
            var user = existing.orElseGet(() -> new UserAccount(normalized, encoder.encode(password), admin));
            if (existing.isPresent()) user.setPasswordHash(encoder.encode(password));
            users.save(user);
        };
    }
}
