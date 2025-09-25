package com.coffeeandcode.app.features.auth.web;

import com.coffeeandcode.app.features.users.domain.User;
import com.coffeeandcode.app.features.users.repo.UserRepository;
import com.coffeeandcode.app.security.JwtUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    record RegisterRequest(@NotBlank String username, @NotBlank String password, String email) {}
    record LoginRequest(@NotBlank String username, @NotBlank String password) {}
    record AuthResponse(String token) {}
    record ChangePasswordRequest(@NotBlank String oldPassword, @NotBlank String newPassword) {}

    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtUtils jwt;

    public AuthController(UserRepository repo, PasswordEncoder encoder, AuthenticationManager authManager, JwtUtils jwt) {
        this.repo = repo; this.encoder = encoder; this.authManager = authManager; this.jwt = jwt;
    }

    @PostMapping("/register")
    public AuthResponse register(@RequestBody RegisterRequest req) {
        if (repo.existsByUsername(req.username())) throw new RuntimeException("Username already exists");
        User u = new User();
        u.setUsername(req.username());
        u.setPasswordHash(encoder.encode(req.password()));
        u.setEmail(req.email());
        u.setEnabled(true);
        repo.save(u);
        return new AuthResponse(jwt.generateToken(u.getUsername()));
    }

    @PostMapping("/login")
    public AuthResponse login(@RequestBody LoginRequest req) {
        var auth = new UsernamePasswordAuthenticationToken(req.username(), req.password());
        authManager.authenticate(auth); // lanza excepción si no valida
        return new AuthResponse(jwt.generateToken(req.username()));
    }



    @PostMapping("/change-password")
    public void changePassword(@RequestBody @Valid ChangePasswordRequest req, Authentication auth) {
        var u = repo.findByUsername(auth.getName()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        if (!encoder.matches(req.oldPassword(), u.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Old password mismatch");
        }
        u.setPasswordHash(encoder.encode(req.newPassword()));
        repo.save(u);
    }
}
