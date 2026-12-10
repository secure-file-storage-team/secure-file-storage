package com.securestorage.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "file_versions")
public class FileVersion {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    private StoredFile file;
    @Column(nullable = false)
    private int versionNumber;
    @Lob
    @Column(nullable = false)
    private byte[] data;           // content encrypted on the client
    @Column(nullable = false)
    private byte[] iv;
    @Column(nullable = false)
    private String sha256;         // hash of the encrypted content
    @Column(length = 1024)
    private byte[] signature;      // digital signature
    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    protected FileVersion() {}

    public FileVersion(StoredFile file, int versionNumber, byte[] data, byte[] iv,
                       String sha256, byte[] signature) {
        this.file = file;
        this.versionNumber = versionNumber;
        this.data = data;
        this.iv = iv;
        this.sha256 = sha256;
        this.signature = signature;
    }

    public Long getId() { return id; }
    public StoredFile getFile() { return file; }
    public int getVersionNumber() { return versionNumber; }
    public byte[] getData() { return data; }
    public byte[] getIv() { return iv; }
    public String getSha256() { return sha256; }
    public byte[] getSignature() { return signature; }
    public Instant getCreatedAt() { return createdAt; }
}
