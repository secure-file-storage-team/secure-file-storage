package com.securestorage.repository;

import com.securestorage.entity.Share;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ShareRepository extends JpaRepository<Share, Long> {
    List<Share> findByRecipientId(Long recipientId);

    List<Share> findByFileId(Long fileId);
}
