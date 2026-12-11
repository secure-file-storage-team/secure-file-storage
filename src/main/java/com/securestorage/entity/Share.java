package com.securestorage.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "shares")
public class Share {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private StoredFile file;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private User recipient;
    @Column(nullable = false, length = 1024)
    private byte[] wrappedKey;     // file key wrapped with the recipient's RSA key
    private Instant expiresAt;     // null = never expires
    @Column(nullable = false)
    private boolean revoked = false;

    protected Share() {}

    public Share(StoredFile file, User recipient, byte[] wrappedKey, Instant expiresAt) {
        this.file = file;
        this.recipient = recipient;
        this.wrappedKey = wrappedKey;
        this.expiresAt = expiresAt;
    }

    public Long getId() { return id; }
    public StoredFile getFile() { return file; }
    public User getRecipient() { return recipient; }
    public byte[] getWrappedKey() { return wrappedKey; }
    public Instant getExpiresAt() { return expiresAt; }
    public boolean isRevoked() { return revoked; }
    public void revoke() { this.revoked = true; }
}
