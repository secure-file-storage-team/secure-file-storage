package com.securestorage.security;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.SecureRandom;
import java.time.*;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class SecurityModuleTest {

    static final RsaKeyService rsa = new RsaKeyService();
    static final SignatureService sig = new SignatureService();
    static KeyPair alice, bob;

    @BeforeAll
    static void keys() throws Exception {
        alice = rsa.generateKeyPair();
        bob = rsa.generateKeyPair();
    }

    static class MutableClock extends Clock {
        Instant now = Instant.parse("2026-12-10T10:00:00Z");
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId z) { return this; }
        public Instant instant() { return now; }
    }

    static byte[] secret() {
        byte[] s = new byte[32];
        new SecureRandom().nextBytes(s);
        return s;
    }

    @Test
    void wrapUnwrapRoundTrip() throws Exception {
        byte[] fileKey = new byte[32];
        new SecureRandom().nextBytes(fileKey);
        byte[] wrapped = rsa.wrapKey(fileKey, bob.getPublic());
        assertArrayEquals(fileKey, rsa.unwrapKey(wrapped, bob.getPrivate()));
    }

    @Test
    void wrongPrivateKeyCannotUnwrap() throws Exception {
        byte[] wrapped = rsa.wrapKey(new byte[32], bob.getPublic());
        assertThrows(GeneralSecurityException.class, () -> rsa.unwrapKey(wrapped, alice.getPrivate()));
    }

    @Test
    void wrapIsRandomized() throws Exception {
        byte[] k = new byte[32];
        assertFalse(Arrays.equals(rsa.wrapKey(k, bob.getPublic()), rsa.wrapKey(k, bob.getPublic())));
    }

    @Test
    void keyEncodingRoundTrip() throws Exception {
        assertEquals(alice.getPublic(), rsa.decodePublicKey(rsa.encodePublicKey(alice.getPublic())));
        assertEquals(alice.getPrivate(), rsa.decodePrivateKey(rsa.encodePrivateKey(alice.getPrivate())));
    }

    @Test
    void signatureVerifies() throws Exception {
        byte[] data = "hello".getBytes(StandardCharsets.UTF_8);
        assertTrue(sig.verify(data, sig.sign(data, alice.getPrivate()), alice.getPublic()));
    }

    @Test
    void tamperedDataFailsVerification() throws Exception {
        byte[] data = "hello".getBytes(StandardCharsets.UTF_8);
        byte[] s = sig.sign(data, alice.getPrivate());
        assertFalse(sig.verify("hellO".getBytes(StandardCharsets.UTF_8), s, alice.getPublic()));
    }

    @Test
    void wrongPublicKeyFailsVerification() throws Exception {
        byte[] data = "hello".getBytes(StandardCharsets.UTF_8);
        byte[] s = sig.sign(data, alice.getPrivate());
        assertFalse(sig.verify(data, s, bob.getPublic()));
    }

    @Test
    void validTokenIsAccepted() {
        MutableClock clock = new MutableClock();
        ShareLinkService svc = new ShareLinkService(secret(), clock);
        String t = svc.create(42L, Duration.ofHours(1));
        assertEquals(42L, svc.verify(t).orElseThrow().fileId());
    }

    @Test
    void expiredTokenIsRejected() {
        MutableClock clock = new MutableClock();
        ShareLinkService svc = new ShareLinkService(secret(), clock);
        String t = svc.create(42L, Duration.ofMinutes(10));
        clock.now = clock.now.plus(Duration.ofMinutes(11));
        assertTrue(svc.verify(t).isEmpty());
    }

    @Test
    void tamperedTokenIsRejected() {
        ShareLinkService svc = new ShareLinkService(secret(), new MutableClock());
        String t = svc.create(42L, Duration.ofHours(1));
        String bad = "x" + t;
        assertTrue(svc.verify(bad).isEmpty());
        assertTrue(svc.verify("garbage").isEmpty());
    }

    @Test
    void tokenFromOtherSecretIsRejected() {
        MutableClock clock = new MutableClock();
        String t = new ShareLinkService(secret(), clock).create(1L, Duration.ofHours(1));
        assertTrue(new ShareLinkService(secret(), clock).verify(t).isEmpty());
    }
}
