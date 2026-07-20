package com.resolveai.model;

import java.time.Instant;

public class UserSession {
    private final String token;
    private final Long userId;
    private final String name;
    private final String email;
    private final Role role;
    private final Instant createdAt;

    public UserSession(String token, Long userId, String name, String email, Role role) {
        this.token = token;
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.role = role;
        this.createdAt = Instant.now();
    }

    public String getToken() {
        return token;
    }

    public Long getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
