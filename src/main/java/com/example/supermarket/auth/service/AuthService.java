package com.example.supermarket.auth.service;

import com.example.supermarket.auth.dto.LoginRequest;
import com.example.supermarket.auth.dto.RegisterRequest;
import com.example.supermarket.auth.dto.TokenResponse;
import com.example.supermarket.users.model.UserAccount;
import com.example.supermarket.users.repository.RoleRepository;
import com.example.supermarket.users.repository.UserRepository;

import com.example.supermarket.shared.ApiException;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwords;
    private final AuthenticationManager authentication;
    private final JwtEncoder encoder;
    private final String issuer;
    private final long ttlMinutes;

    public AuthService(UserRepository users, RoleRepository roles, PasswordEncoder passwords,
                       AuthenticationManager authentication, JwtEncoder encoder,
                       @Value("${app.jwt.issuer}") String issuer, @Value("${app.jwt.ttl-minutes}") long ttlMinutes) {
        this.users = users; this.roles = roles; this.passwords = passwords;
        this.authentication = authentication; this.encoder = encoder;
        this.issuer = issuer; this.ttlMinutes = ttlMinutes;
    }

    @Transactional
    public void register(RegisterRequest request) {
        String email = normalize(request.email());
        if (users.existsByEmail(email)) throw new ApiException(HttpStatus.CONFLICT, "EMAIL_EXISTS", "El correo ya está registrado");
        var customer = roles.findByName("CUSTOMER").orElseThrow(() -> new IllegalStateException("Rol CUSTOMER ausente"));
        users.save(new UserAccount(email, passwords.encode(request.password()), customer));
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest request) {
        String email = normalize(request.email());
        try {
            authentication.authenticate(new UsernamePasswordAuthenticationToken(email, request.password()));
        } catch (BadCredentialsException ex) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "Credenciales inválidas");
        }
        UserAccount user = users.findByEmail(email).orElseThrow();
        Instant now = Instant.now();
        // El token lleva roles; los cambios de permisos se reflejan al iniciar sesión de nuevo.
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer(issuer).issuedAt(now)
            .expiresAt(now.plus(Duration.ofMinutes(ttlMinutes))).subject(user.getEmail())
            .claim("userId", user.getId())
            .claim("roles", user.getRoles().stream().map(role -> role.getName()).toList()).build();
        String token = encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new TokenResponse(token, "Bearer", Duration.ofMinutes(ttlMinutes).toSeconds());
    }

    private String normalize(String email) { return email.trim().toLowerCase(Locale.ROOT); }
}
