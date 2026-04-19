package com.securevault.service.impl;

import com.securevault.adapter.CryptoAdapter;
import com.securevault.service.CryptoService;
import java.security.KeyPair;
import org.springframework.stereotype.Service;

@Service
public class CryptoServiceImpl implements CryptoService {

    private final CryptoAdapter cryptoAdapter;

    public CryptoServiceImpl(CryptoAdapter cryptoAdapter) {
        this.cryptoAdapter = cryptoAdapter;
    }

    @Override
    public String generateHash(String payload) {
        return cryptoAdapter.hash(payload);
    }

    @Override
    public String generateHash(byte[] content) {
        return cryptoAdapter.hash(content);
    }

    @Override
    public KeyPair generateKeyPair() {
        return cryptoAdapter.generateKeyPair();
    }

    @Override
    public String encodePrivateKey(KeyPair keyPair) {
        return cryptoAdapter.encodePrivateKey(keyPair);
    }

    @Override
    public String encodePublicKey(KeyPair keyPair) {
        return cryptoAdapter.encodePublicKey(keyPair);
    }

    @Override
    public String sign(String payload, String base64PrivateKey) {
        return cryptoAdapter.sign(payload, base64PrivateKey);
    }

    @Override
    public boolean verifySignature(String payload, String signature, String base64PublicKey) {
        return cryptoAdapter.verify(payload, signature, base64PublicKey);
    }
}
