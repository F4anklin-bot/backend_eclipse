package com.gesmarche.eclipsebackend.auth;

import com.gesmarche.eclipsebackend.security.JwtService;
import com.gesmarche.eclipsebackend.user.Role;
import com.gesmarche.eclipsebackend.user.User;
import com.gesmarche.eclipsebackend.user.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JavaMailSender mailSender;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService, JavaMailSender mailSender) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.mailSender = mailSender;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            // Validation des données
            if (request == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "Les données d'inscription sont requises"));
            }
            
            // Validation du nom d'utilisateur
            if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Le nom d'utilisateur est requis"));
            }
            
            // Validation du mot de passe
            if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Le mot de passe est requis"));
            }
            
            if (request.getPassword().length() < 6) {
                return ResponseEntity.badRequest().body(Map.of("message", "Le mot de passe doit contenir au moins 6 caractères"));
            }
            
            // Vérification si l'utilisateur existe déjà
            if (userRepository.findByUsername(request.getUsername()).isPresent()) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Ce nom d'utilisateur existe déjà"));
            }
            
            // Vérification de l'email si fourni
            if (request.getEmail() != null && !request.getEmail().isBlank()) {
                if (!request.getEmail().matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
                    return ResponseEntity.badRequest().body(Map.of("message", "Format d'email invalide"));
                }
                
                if (userRepository.findByEmail(request.getEmail()).isPresent()) {
                    return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", "Cet email est déjà utilisé"));
                }
            }
            
            // Création de l'utilisateur
            User user = new User();
            user.setUsername(request.getUsername());
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
            user.setRole(request.getRole() != null ? request.getRole() : Role.USER); // Rôle par défaut si non spécifié
            
            if (request.getEmail() != null && !request.getEmail().isBlank()) {
                user.setEmail(request.getEmail());
            }
            
            userRepository.save(user);
            
            // Génération du token
            Map<String, Object> claims = new HashMap<>();
            claims.put("role", user.getRole().name());
            String token = jwtService.generateToken(user.getUsername(), claims);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "token", token,
                "role", user.getRole().name(),
                "username", user.getUsername()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur lors de l'inscription: " + e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {
            // Validation des données
            if (request == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "Les données de connexion sont requises"));
            }
            
            // Validation du nom d'utilisateur
            if (request.getUsername() == null || request.getUsername().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Le nom d'utilisateur est requis"));
            }
            
            // Validation du mot de passe
            if (request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Le mot de passe est requis"));
            }
            
            // Vérification des identifiants
            return userRepository.findByUsername(request.getUsername())
                    .filter(u -> passwordEncoder.matches(request.getPassword(), u.getPasswordHash()))
                    .map(u -> {
                        Map<String, Object> claims = new HashMap<>();
                        claims.put("role", u.getRole().name());
                        String token = jwtService.generateToken(u.getUsername(), claims);
                        return ResponseEntity.ok(Map.of(
                            "token", token, 
                            "role", u.getRole().name(),
                            "username", u.getUsername()
                        ));
                    })
                    .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(Map.of("message", "Identifiants invalides")));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur lors de la connexion: " + e.getMessage()));
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestParam("email") String email) {
        try {
            // Validation de l'email
            if (email == null || email.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "L'adresse email est requise"));
            }
            
            if (!email.matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
                return ResponseEntity.badRequest().body(Map.of("message", "Format d'email invalide"));
            }
            
            // Recherche de l'utilisateur par email
            return userRepository.findByEmail(email)
                    .map(user -> {
                        try {
                            // Génération du token de réinitialisation
                            String rawResetToken = jwtService.generateToken(user.getUsername(), 
                                    Map.of("purpose", "password_reset", "exp", System.currentTimeMillis() + 3600000)); // 1 heure d'expiration
                            
                            // Envoi de l'email
                            SimpleMailMessage message = new SimpleMailMessage();
                            message.setTo(email);
                            message.setSubject("Réinitialisation de mot de passe");
                            message.setText("Utilisez ce lien pour réinitialiser votre mot de passe: " +
                                    "http://localhost:5173/reset-password?token=" + rawResetToken + "\n\n" +
                                    "Ce lien expirera dans 1 heure.");
                            mailSender.send(message);
                            
                            return ResponseEntity.ok(Map.of("message", "Un email de réinitialisation a été envoyé"));
                        } catch (Exception e) {
                            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                    .body(Map.of("message", "Erreur lors de l'envoi de l'email: " + e.getMessage()));
                        }
                    })
                    .orElseGet(() -> ResponseEntity.ok(Map.of("message", "Si cette adresse email est associée à un compte, un email de réinitialisation a été envoyé"))); // ne pas révéler si l'email existe
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur lors du traitement de la demande: " + e.getMessage()));
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestParam("token") String token, @RequestParam("password") String newPassword) {
        try {
            // Validation des données
            if (token == null || token.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Le token est requis"));
            }
            
            if (newPassword == null || newPassword.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Le nouveau mot de passe est requis"));
            }
            
            if (newPassword.length() < 6) {
                return ResponseEntity.badRequest().body(Map.of("message", "Le mot de passe doit contenir au moins 6 caractères"));
            }
            
            // Vérification du token et extraction du nom d'utilisateur
            try {
                // Vérifier si le token a un but de réinitialisation de mot de passe
                Map<String, Object> claims = jwtService.extractAllClaims(token);
                if (!"password_reset".equals(claims.get("purpose"))) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body(Map.of("message", "Token invalide ou expiré"));
                }
                
                String username = jwtService.extractUsername(token);
                
                // Recherche de l'utilisateur et mise à jour du mot de passe
                return userRepository.findByUsername(username)
                        .map(user -> {
                            try {
                                user.setPasswordHash(passwordEncoder.encode(newPassword));
                                userRepository.save(user);
                                return ResponseEntity.ok(Map.of("message", "Mot de passe réinitialisé avec succès"));
                            } catch (Exception e) {
                                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                        .body(Map.of("message", "Erreur lors de la mise à jour du mot de passe: " + e.getMessage()));
                            }
                        })
                        .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body(Map.of("message", "Utilisateur non trouvé")));
            } catch (Exception e) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("message", "Token invalide ou expiré"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur lors du traitement de la demande: " + e.getMessage()));
        }
    }


}


