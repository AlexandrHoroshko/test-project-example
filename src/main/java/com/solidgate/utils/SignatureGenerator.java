package com.solidgate.utils;

import com.google.common.hash.Hashing;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

public final class SignatureGenerator {

    private SignatureGenerator() {
    }

    /**
     * Generates a signature for Solidgate API requests
     *
     * @param publicKey  The merchant public key
     * @param jsonString The JSON request body as string
     * @param secretKey  The merchant secret key
     * @return Base64 encoded signature
     */
    public static String generateSignature(String publicKey, String jsonString, String secretKey) {
        String text = publicKey + jsonString + publicKey;
        byte[] hashedBytes = Hashing.hmacSha512(secretKey.getBytes())
                .hashString(text, StandardCharsets.UTF_8).toString().getBytes();
        return Base64.getEncoder().encodeToString(hashedBytes);
    }

    /**
     * Generates a signature for requests without body (GET requests)
     *
     * @param publicKey The merchant public key
     * @param secretKey The merchant secret key
     * @return Base64 encoded signature
     */
    public static String generateSignatureWithoutBody(String publicKey, String secretKey) {
        return generateSignature(publicKey, "", secretKey);
    }
}