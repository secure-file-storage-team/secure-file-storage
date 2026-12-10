package com.securestorage.repository;

import com.securestorage.entity.FileVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FileVersionRepository extends JpaRepository<FileVersion, Long> {
    List<FileVersion> findByFileIdOrderByVersionNumberDesc(Long fileId);

    Optional<FileVersion> findTopByFileIdOrderByVersionNumberDesc(Long fileId);
}
