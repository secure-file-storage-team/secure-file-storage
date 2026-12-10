package com.securestorage.crypto;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public class CryptoDemo {

    public static void main(String[] args) {
        String text = "Confidential file: contract #42, salary report";
        char[] password = "MyStrongPassword123".toCharArray();
        byte[] original = text.getBytes(StandardCharsets.UTF_8);

        System.out.println("=== Secure File Storage: crypto demo ===");
        System.out.println("1. Original text : " + text);
        System.out.println("   SHA-256 hash  : " + HashUtil.sha256Hex(original));

        byte[] salt = KeyDerivation.newSalt();
        SecretKey key = KeyDerivation.deriveKey(password, salt);
        System.out.println("2. PBKDF2 (" + KeyDerivation.ITERATIONS + " iterations) -> "
                + key.getEncoded().length * 8 + "-bit AES key derived from the password");

        byte[] encrypted = AesGcmCipher.encrypt(original, key);
        System.out.println("3. AES-256-GCM encrypted (Base64): " + Base64.getEncoder().encodeToString(encrypted));

        byte[] decrypted = AesGcmCipher.decrypt(encrypted, key);
        System.out.println("4. Decrypted text: " + new String(decrypted, StandardCharsets.UTF_8));
        System.out.println("   Integrity check (SHA-256 matches): " + HashUtil.matches(decrypted, HashUtil.sha256Hex(original)));

        SecretKey wrongKey = KeyDerivation.deriveKey("WrongPassword".toCharArray(), salt);
        try {
            AesGcmCipher.decrypt(encrypted, wrongKey);
            System.out.println("5. Wrong password: decrypted (this should not happen)");
        } catch (CryptoException e) {
            System.out.println("5. Wrong password -> " + e.getMessage());
        }

        byte[] tampered = encrypted.clone();
        tampered[tampered.length - 1] ^= 1;
        try {
            AesGcmCipher.decrypt(tampered, key);
            System.out.println("6. Tampered file: decrypted (this should not happen)");
        } catch (CryptoException e) {
            System.out.println("6. Tampered file  -> " + e.getMessage());
        }
    }
}