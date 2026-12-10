package com.securestorage.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "users")
public class User {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, unique = true)
    private String username;
    @Column(nullable = false)
    private String passwordHash;   // PBKDF2 hash (Base64)
    @Column(nullable = false)
    private String salt;           // Base64
    @Column(nullable = false, length = 2000)
    private String publicKey;      // RSA public key (Base64)
    @Column(nullable = false)
    private String role = "USER";
    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected User() {}

    public User(String username, String passwordHash, String salt, String publicKey) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.publicKey = publicKey;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getSalt() { return salt; }
    public String getPublicKey() { return publicKey; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public Instant getCreatedAt() { return createdAt; }
}
