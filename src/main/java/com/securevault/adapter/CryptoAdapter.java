package com.securevault.adapter;

import java.security.KeyPair;

/**
 * DESIGN PATTERN: Adapter Pattern (Structural)
 * DESIGN PRINCIPLES: DIP (Dependency Inversion), SRP (Single Responsibility)
 *
 * This interface acts as an adapter that abstracts cryptographic operations,
 * decoupling the application from specific cryptographic library implementations.
 *
 * DESIGN PATTERN EXPLANATION:
 * - Adapter Pattern: Wraps Java Cryptography Architecture (JCA) into a domain-specific interface.
 *   This allows switching cryptographic implementations (e.g., from JCA to Bouncy Castle)
 *   without affecting the rest of the application.
 *
 * DESIGN PRINCIPLES:
 * - Dependency Inversion Principle (DIP): Services depend on this CryptoAdapter interface,
 *   not on concrete JCA classes. This allows runtime selection of cryptographic implementations.
 *
 * - Single Responsibility Principle (SRP): This interface has one responsibility:
 *   defining the contract for cryptographic operations. Implementation details are hidden.
 *
 * KEY CRYPTOGRAPHIC OPERATIONS:
 * 1. Hashing: Generates SHA-256 hashes of certificates for integrity checking
 * 2. Key Generation: Creates RSA key pairs for institution digital signatures
 * 3. Key Encoding: Converts binary keys to Base64 for storage in database
 * 4. Signing: Creates RSA digital signatures on certificate hashes
 * 5. Verification: Validates RSA signatures using institution public keys
 *
 * SECURITY IMPLICATIONS:
 * - SHA-256 provides strong collision resistance for integrity verification
 * - RSA-2048+ provides cryptographic non-repudiation (institution cannot deny signing)
 * - Private keys are stored encrypted in database and never transmitted
 * - This adapter ensures that cryptographic best practices are centralized and consistent
 *
 * EXTENSIBILITY:
 * New implementations could support:
 * - Different hash algorithms (SHA-512, BLAKE2)
 * - Different signature algorithms (ECDSA, EdDSA)
 * - Hardware security modules (HSM) for key storage
 * - Blockchain-based verification
 *
 * All without modifying services that depend on this interface.
 */
public interface CryptoAdapter {

    /**
     * Generates a SHA-256 hash of a payload string.
     * @param payload the string payload to hash
     * @return hex-encoded hash
     */
    String hash(String payload);

    /**
     * Generates a SHA-256 hash of binary content.
     * @param content the binary content to hash
     * @return hex-encoded hash
     */
    String hash(byte[] content);

    /**
     * Generates an RSA-2048 key pair for digital signatures.
     * @return KeyPair containing public and private keys
     */
    KeyPair generateKeyPair();

    /**
     * Encodes private key to Base64 format for database storage.
     * @param keyPair the key pair containing private key
     * @return Base64-encoded private key
     */
    String encodePrivateKey(KeyPair keyPair);

    /**
     * Encodes public key to Base64 format for database storage.
     * @param keyPair the key pair containing public key
     * @return Base64-encoded public key
     */
    String encodePublicKey(KeyPair keyPair);

    /**
     * Signs a payload using RSA private key.
     * @param payload the payload to sign
     * @param base64PrivateKey the Base64-encoded private key
     * @return Base64-encoded signature
     */
    String sign(String payload, String base64PrivateKey);

    /**
     * Verifies an RSA signature using public key.
     * @param payload the original payload
     * @param signature the Base64-encoded signature
     * @param base64PublicKey the Base64-encoded public key
     * @return true if signature is valid, false otherwise
     */
    boolean verify(String payload, String signature, String base64PublicKey);
}
