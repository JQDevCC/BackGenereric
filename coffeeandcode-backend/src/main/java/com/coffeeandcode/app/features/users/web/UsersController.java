package com.coffeeandcode.app.features.users.web;

import com.coffeeandcode.app.features.users.domain.User;
import com.coffeeandcode.app.features.users.repo.UserRepository;
import com.coffeeandcode.app.features.users.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UsersController {

    private final UserRepository repo;
    private final UserService service;
    private final PasswordEncoder encoder;
    public UsersController(UserRepository repo, UserService service, PasswordEncoder encoder) {
        this.repo = repo; this.service = service; this.encoder = encoder;
    }
    // ---------- Perfil propio (cualquier usuario logueado) ----------
    @GetMapping("/me")
    public UserDtos.UserResponse me(Authentication auth) {
        var u = repo.findByUsername(auth.getName()).orElseThrow();
        return map(u);
    }

    // ---------- ADMIN ----------
    @GetMapping
    public Page<UserDtos.UserResponse> list(@RequestParam(required = false) String q, Pageable pageable) {
        var page = (q == null || q.isBlank())
                ? repo.findAll(pageable)
                : repo.findByUsernameContainingIgnoreCaseOrEmailContainingIgnoreCase(q, q, pageable);
        return page.map(this::map);
    }

    @GetMapping("/{id}")
    public UserDtos.UserResponse get(@PathVariable Long id) {
        var u = repo.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        return map(u);
    }

    @PostMapping
    public UserDtos.UserResponse create(@RequestBody @Valid UserDtos.CreateUserRequest req) {
        return map(service.create(req));
    }

    @PutMapping("/{id}")
    public UserDtos.UserResponse update(@PathVariable Long id, @RequestBody @Valid UserDtos.UpdateUserRequest req) {
        return map(service.update(id, req));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) { service.delete(id); }

    // ---------- mapper ----------
    private UserDtos.UserResponse map(User u) {
        var roleNames = u.getRoles()==null ? List.<String>of()
                : u.getRoles().stream().map(r -> r.getName()).toList();
        return new UserDtos.UserResponse(u.getId(), u.getUsername(), u.getEmail(),
                u.getEnabled(), roleNames, u.getCreatedAt());
    }

    record AdminSetPasswordRequest(@NotBlank String newPassword) {}

    // endpoint:
    @PutMapping("/{id}/password")
    public void adminSetPassword(@PathVariable Long id, @RequestBody @Valid AdminSetPasswordRequest req) {
        var u = repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        u.setPasswordHash(encoder.encode(req.newPassword()));
        repo.save(u);
    }
}