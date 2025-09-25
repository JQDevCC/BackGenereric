package com.coffeeandcode.app.features.roles.web;

import com.coffeeandcode.app.features.roles.domain.Role;
import com.coffeeandcode.app.features.roles.repo.RoleRepository;
import com.coffeeandcode.app.features.users.repo.UserRepository;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    record CreateRoleReq(@NotBlank String name) {}
    record AssignRoleReq(@NotBlank String username, @NotBlank String roleName) {}

    private final RoleRepository roleRepo;
    private final UserRepository userRepo;

    public RoleController(RoleRepository roleRepo, UserRepository userRepo) {
        this.roleRepo = roleRepo; this.userRepo = userRepo;
    }

    @PostMapping
    public Role create(@RequestBody CreateRoleReq req) {
        roleRepo.findByName(req.name()).ifPresent(r -> { throw new RuntimeException("Role exists"); });
        var r = new Role(); r.setName(req.name());
        return roleRepo.save(r);
    }

    @PostMapping("/assign")
    public String assign(@RequestBody AssignRoleReq req) {
        var user = userRepo.findByUsername(req.username())
                .orElseThrow(() -> new RuntimeException("User not found"));
        var role = roleRepo.findByName(req.roleName())
                .orElseThrow(() -> new RuntimeException("Role not found"));

        var roles = user.getRoles();
        if (roles == null) roles = Set.of(role);
        else roles = new java.util.HashSet<>(roles) {{ add(role); }};
        user.setRoles(roles);
        userRepo.save(user);
        return "OK";
    }
}
