package com.securestorage.crypto;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class HashUtil {

    private HashUtil() {
    }

    public static byte[] sha256(byte[] data) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(data);
        } catch (NoSuchAlgorithmException e) {
            throw new CryptoException("SHA-256 is not available", e);
        }
    }

    public static String sha256Hex(byte[] data) {
        return HexFormat.of().formatHex(sha256(data));
    }

    /** Файлдың тұтастығын тексереді: хэш күтілген мәнмен сәйкес пе. */
    public static boolean matches(byte[] data, String expectedHex) {
        byte[] actual = sha256Hex(data).getBytes(StandardCharsets.UTF_8);
        byte[] expected = expectedHex.toLowerCase().getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(actual, expected);
    }
}