package com.example.practik.models;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private String id;
    private String email;
    private String name;
    private String displayName;
    private String role;
    private String token;

    public User(String id, String email, String name, String role, String token) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.displayName = name;
        this.role = role;
        this.token = token;
    }

    public User(String id, String displayName, String email, String role) {
        this.id = id;
        this.displayName = displayName;
        this.email = email;
        this.role = role;
    }

    public String getDisplayName() {
        return displayName != null ? displayName : name;
    }
}