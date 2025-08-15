package com.gesmarche.eclipsebackend.user;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/users")
@CrossOrigin
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> list() {
        try {
            List<UserDto> users = userRepository.findAll().stream()
                    .map(UserDto::fromEntity)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur lors de la récupération des utilisateurs: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> get(@PathVariable Long id) {
        try {
            return userRepository.findById(id)
                    .map(UserDto::fromEntity)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(Map.of("message", "Utilisateur non trouvé avec l'ID: " + id)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur lors de la récupération de l'utilisateur: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            if (!userRepository.existsById(id)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Utilisateur non trouvé avec l'ID: " + id));
            }
            userRepository.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "Utilisateur supprimé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur lors de la suppression de l'utilisateur: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}/role")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> updateRole(@PathVariable Long id, @RequestBody UpdateRoleRequest body) {
        try {
            // Validation des données
            if (body == null || body.role == null || body.role.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Le rôle est requis"));
            }
            
            return userRepository.findById(id)
                    .map(u -> {
                        try {
                            Role newRole = Role.valueOf(body.role);
                            u.setRole(newRole);
                            userRepository.save(u);
                            return ResponseEntity.ok(UserDto.fromEntity(u));
                        } catch (IllegalArgumentException ex) {
                            return ResponseEntity.badRequest()
                                    .body(Map.of("message", "Rôle invalide: " + body.role + ". Les valeurs valides sont: " + 
                                            String.join(", ", java.util.Arrays.stream(Role.values())
                                                    .map(Enum::name)
                                                    .toArray(String[]::new))));
                        } catch (Exception e) {
                            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                    .body(Map.of("message", "Erreur lors de la mise à jour du rôle: " + e.getMessage()));
                        }
                    })
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(Map.of("message", "Utilisateur non trouvé avec l'ID: " + id)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur lors du traitement de la requête: " + e.getMessage()));
        }
    }

    public static class UserDto {
        public Long id;
        public String username;
        public String role;

        public static UserDto fromEntity(User u) {
            UserDto dto = new UserDto();
            dto.id = u.getId();
            dto.username = u.getUsername();
            dto.role = u.getRole() != null ? u.getRole().name() : null;
            return dto;
        }
    }

    public static class UpdateRoleRequest {
        public String role;
    }
}


