package com.securestorage.security;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

/** Мерзімі бар сілтеме токені: base64url(payload).base64url(HMAC-SHA256). */
public final class ShareLinkService {

    public record ShareToken(long fileId, Instant expiresAt) {}

    private final byte[] secret;
    private final Clock clock;

    public ShareLinkService(byte[] secret, Clock clock) {
        if (secret == null || secret.length < 32) {
            throw new IllegalArgumentException("Secret кемінде 32 байт болуы керек");
        }
        this.secret = secret.clone();
        this.clock = clock;
    }

    public String create(long fileId, Duration ttl) {
        long exp = clock.instant().plus(ttl).getEpochSecond();
        String payload = fileId + ":" + exp;
        byte[] p = payload.getBytes(StandardCharsets.UTF_8);
        return b64(p) + "." + b64(hmac(p));
    }

    public Optional<ShareToken> verify(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 2) return Optional.empty();
            byte[] payload = Base64.getUrlDecoder().decode(parts[0]);
            byte[] mac = Base64.getUrlDecoder().decode(parts[1]);
            if (!MessageDigest.isEqual(hmac(payload), mac)) return Optional.empty();

            String[] f = new String(payload, StandardCharsets.UTF_8).split(":");
            Instant exp = Instant.ofEpochSecond(Long.parseLong(f[1]));
            if (!clock.instant().isBefore(exp)) return Optional.empty();
            return Optional.of(new ShareToken(Long.parseLong(f[0]), exp));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    private byte[] hmac(byte[] data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return mac.doFinal(data);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String b64(byte[] b) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }
}