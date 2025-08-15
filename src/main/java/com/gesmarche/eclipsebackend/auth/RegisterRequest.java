package com.gesmarche.eclipsebackend.auth;

import com.gesmarche.eclipsebackend.user.Role;

public class RegisterRequest {
    private String username;
    private String password;
    private Role role;
    private String email;

    // Constructeur par défaut
    public RegisterRequest() {}

    // Constructeur avec paramètres
    public RegisterRequest(String username, String password, Role role, String email) {
        this.username = username;
        this.password = password;
        this.role = role;
        this.email = email;
    }

    // Getters et Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
