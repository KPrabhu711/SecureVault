package com.securevault.adapter;

import java.security.KeyPair;

public interface CryptoAdapter {

    String hash(String payload);

    String hash(byte[] content);

    KeyPair generateKeyPair();

    String encodePrivateKey(KeyPair keyPair);

    String encodePublicKey(KeyPair keyPair);

    String sign(String payload, String base64PrivateKey);

    boolean verify(String payload, String signature, String base64PublicKey);
}
