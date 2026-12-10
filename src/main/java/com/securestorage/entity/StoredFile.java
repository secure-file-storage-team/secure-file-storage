package com.securestorage.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "files")
public class StoredFile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private User owner;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected StoredFile() {}

    public StoredFile(User owner, String name) {
        this.owner = owner;
        this.name = name;
    }

    public Long getId() { return id; }
    public User getOwner() { return owner; }
    public String getName() { return name; }
    public Instant getCreatedAt() { return createdAt; }
}
