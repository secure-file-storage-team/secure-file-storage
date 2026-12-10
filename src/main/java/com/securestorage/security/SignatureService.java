package com.securestorage.security;
import java.security.*;

/** Электрондық қолтаңба (SHA256withRSA). */
public final class SignatureService {

    public byte[] sign(byte[] data, PrivateKey key) throws GeneralSecurityException {
        Signature s = Signature.getInstance("SHA256withRSA");
        s.initSign(key);
        s.update(data);
        return s.sign();
    }

    public boolean verify(byte[] data, byte[] signature, PublicKey key) throws GeneralSecurityException {
        Signature s = Signature.getInstance("SHA256withRSA");
        s.initVerify(key);
        s.update(data);
        try {
            return s.verify(signature);
        } catch (SignatureException e) {
            return false;
        }
    }
}