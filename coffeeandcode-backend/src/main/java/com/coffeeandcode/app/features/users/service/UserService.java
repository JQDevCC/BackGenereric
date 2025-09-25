package com.coffeeandcode.app.features.users.service;

import com.coffeeandcode.app.features.roles.repo.RoleRepository;
import com.coffeeandcode.app.features.users.domain.User;
import com.coffeeandcode.app.features.users.repo.UserRepository;
import com.coffeeandcode.app.features.users.web.UserDtos;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;

@Service
public class UserService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, RoleRepository roles, PasswordEncoder encoder) {
        this.users = users; this.roles = roles; this.encoder = encoder;
    }

    @Transactional
    public User create(UserDtos.CreateUserRequest req) {
        if (users.existsByUsername(req.username())) throw new RuntimeException("Username exists");
        var u = new User();
        u.setUsername(req.username());
        u.setPasswordHash(encoder.encode(req.password()));
        u.setEmail(req.email());
        u.setEnabled(true);
        if (req.roles()!=null && !req.roles().isEmpty()) {
            var set = new HashSet<>(req.roles().stream()
                    .map(name -> roles.findByName(name)
                            .orElseThrow(() -> new RuntimeException("Role not found: " + name)))
                    .toList());
            u.setRoles(set);
        }
        return users.save(u);
    }

    @Transactional
    public User update(Long id, UserDtos.UpdateUserRequest req) {
        var u = users.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        if (req.email()!=null) u.setEmail(req.email());
        if (req.enabled()!=null) u.setEnabled(req.enabled());
        if (req.password()!=null && !req.password().isBlank()) {
            u.setPasswordHash(encoder.encode(req.password()));
        }
        if (req.roles()!=null) {
            var set = new HashSet<>(req.roles().stream()
                    .map(name -> roles.findByName(name)
                            .orElseThrow(() -> new RuntimeException("Role not found: " + name)))
                    .toList());
            u.setRoles(set);
        }
        return users.save(u);
    }

    @Transactional
    public void delete(Long id) {
        if (!users.existsById(id)) throw new RuntimeException("User not found");
        users.deleteById(id);
    }
}
