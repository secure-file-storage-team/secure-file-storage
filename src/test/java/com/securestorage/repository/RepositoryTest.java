package com.securestorage.repository;

import com.securestorage.entity.FileVersion;
import com.securestorage.entity.Share;
import com.securestorage.entity.StoredFile;
import com.securestorage.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class RepositoryTest {

    @Autowired UserRepository users;
    @Autowired StoredFileRepository files;
    @Autowired FileVersionRepository versions;
    @Autowired ShareRepository shares;

    private User newUser(String name) {
        return users.save(new User(name, "hash", "salt", "pubkey"));
    }

    @Test
    void findsUserByUsername() {
        newUser("aibatyr");
        assertTrue(users.findByUsername("aibatyr").isPresent());
        assertTrue(users.existsByUsername("aibatyr"));
        assertFalse(users.existsByUsername("nobody"));
    }

    @Test
    void versionsAreReturnedNewestFirst() {
        StoredFile f = files.save(new StoredFile(newUser("owner"), "doc.txt"));
        versions.save(new FileVersion(f, 1, new byte[]{1}, new byte[12], "h1", null));
        versions.save(new FileVersion(f, 2, new byte[]{2}, new byte[12], "h2", null));

        List<FileVersion> list = versions.findByFileIdOrderByVersionNumberDesc(f.getId());
        assertEquals(2, list.get(0).getVersionNumber());
        assertEquals(2, versions.findTopByFileIdOrderByVersionNumberDesc(f.getId())
                .orElseThrow().getVersionNumber());
    }

    @Test
    void shareIsFoundByRecipient() {
        User owner = newUser("owner");
        User bob = newUser("bob");
        StoredFile f = files.save(new StoredFile(owner, "a.txt"));
        shares.save(new Share(f, bob, new byte[]{9, 9}, Instant.now().plusSeconds(3600)));

        List<Share> found = shares.findByRecipientId(bob.getId());
        assertEquals(1, found.size());
        assertArrayEquals(new byte[]{9, 9}, found.get(0).getWrappedKey());
    }
}
