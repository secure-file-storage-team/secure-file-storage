package com.securestorage.crypto;

import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class CryptoTest {

    private static final byte[] DATA = "secret file content".getBytes(StandardCharsets.UTF_8);
    private static final byte[] ABC = "abc".getBytes(StandardCharsets.UTF_8);
    private static final String ABC_SHA256 =
            "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad";

    @Test
    void encryptThenDecryptReturnsOriginal() {
        SecretKey key = AesGcmCipher.generateKey();
        byte[] encrypted = AesGcmCipher.encrypt(DATA, key);
        assertArrayEquals(DATA, AesGcmCipher.decrypt(encrypted, key));
    }

    @Test
    void sameInputGivesDifferentCiphertext() {
        SecretKey key = AesGcmCipher.generateKey();
        assertFalse(java.util.Arrays.equals(
                AesGcmCipher.encrypt(DATA, key), AesGcmCipher.encrypt(DATA, key)));
    }

    @Test
    void wrongKeyFails() {
        byte[] encrypted = AesGcmCipher.encrypt(DATA, AesGcmCipher.generateKey());
        SecretKey other = AesGcmCipher.generateKey();
        assertThrows(CryptoException.class, () -> AesGcmCipher.decrypt(encrypted, other));
    }

    @Test
    void tamperedDataFails() {
        SecretKey key = AesGcmCipher.generateKey();
        byte[] encrypted = AesGcmCipher.encrypt(DATA, key);
        encrypted[encrypted.length - 1] ^= 1;
        assertThrows(CryptoException.class, () -> AesGcmCipher.decrypt(encrypted, key));
    }

    @Test
    void tooShortDataFails() {
        SecretKey key = AesGcmCipher.generateKey();
        assertThrows(CryptoException.class, () -> AesGcmCipher.decrypt(new byte[5], key));
    }

    @Test
    void sha256KnownVector() {
        assertEquals(ABC_SHA256, HashUtil.sha256Hex(ABC));
    }

    @Test
    void sha256MatchesIgnoresCase() {
        assertTrue(HashUtil.matches(ABC, ABC_SHA256.toUpperCase()));
    }

    @Test
    void sha256DetectsModifiedData() {
        assertFalse(HashUtil.matches("abd".getBytes(StandardCharsets.UTF_8), ABC_SHA256));
    }

    @Test
    void samePasswordAndSaltGiveSameKey() {
        byte[] salt = KeyDerivation.newSalt();
        SecretKey a = KeyDerivation.deriveKey("password".toCharArray(), salt);
        SecretKey b = KeyDerivation.deriveKey("password".toCharArray(), salt);
        assertArrayEquals(a.getEncoded(), b.getEncoded());
    }

    @Test
    void differentSaltGivesDifferentKey() {
        SecretKey a = KeyDerivation.deriveKey("password".toCharArray(), KeyDerivation.newSalt());
        SecretKey b = KeyDerivation.deriveKey("password".toCharArray(), KeyDerivation.newSalt());
        assertFalse(java.util.Arrays.equals(a.getEncoded(), b.getEncoded()));
    }

    @Test
    void differentPasswordGivesDifferentKey() {
        byte[] salt = KeyDerivation.newSalt();
        SecretKey a = KeyDerivation.deriveKey("password1".toCharArray(), salt);
        SecretKey b = KeyDerivation.deriveKey("password2".toCharArray(), salt);
        assertFalse(java.util.Arrays.equals(a.getEncoded(), b.getEncoded()));
    }

    @Test
    void derivedKeyIs256Bits() {
        SecretKey key = KeyDerivation.deriveKey("password".toCharArray(), KeyDerivation.newSalt());
        assertEquals(32, key.getEncoded().length);
    }

    @Test
    void passwordBasedRoundTrip() {
        byte[] salt = KeyDerivation.newSalt();
        byte[] encrypted = AesGcmCipher.encrypt(DATA, KeyDerivation.deriveKey("pass".toCharArray(), salt));
        byte[] decrypted = AesGcmCipher.decrypt(encrypted, KeyDerivation.deriveKey("pass".toCharArray(), salt));
        assertArrayEquals(DATA, decrypted);
    }
}
