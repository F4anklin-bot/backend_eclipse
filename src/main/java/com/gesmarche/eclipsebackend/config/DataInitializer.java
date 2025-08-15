package com.gesmarche.eclipsebackend.config;

import com.gesmarche.eclipsebackend.user.Role;
import com.gesmarche.eclipsebackend.user.User;
import com.gesmarche.eclipsebackend.user.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        ensureUser("admin", "admin123", Role.ADMIN);
        ensureUser("supervisor", "super123", Role.SUPERVISOR);
    }

    private void ensureUser(String username, String rawPassword, Role role) {
        userRepository.findByUsername(username).ifPresentOrElse(
                existing -> {
                    // Ensure role is correct; do not change password if already set
                    if (existing.getRole() != role) {
                        existing.setRole(role);
                        userRepository.save(existing);
                    }
                },
                () -> {
                    User user = new User();
                    user.setUsername(username);
                    user.setPasswordHash(passwordEncoder.encode(rawPassword));
                    user.setRole(role);
                    userRepository.save(user);
                }
        );
    }
}


