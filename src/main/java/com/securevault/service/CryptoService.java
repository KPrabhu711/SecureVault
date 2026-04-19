package com.securevault.service;

import java.security.KeyPair;

public interface CryptoService {

    String generateHash(String payload);

    String generateHash(byte[] content);

    KeyPair generateKeyPair();

    String encodePrivateKey(KeyPair keyPair);

    String encodePublicKey(KeyPair keyPair);

    String sign(String payload, String base64PrivateKey);

    boolean verifySignature(String payload, String signature, String base64PublicKey);
}
