package com.solidgate.api.common.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solidgate.config.ConfigManager;
import com.solidgate.utils.SignatureGenerator;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okio.Buffer;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;

/**
 * OkHttp interceptor for automatic authentication header injection
 * Handles signature generation and merchant key injection for all requests
 */
public class AuthenticationInterceptor implements Interceptor {

    // region Variables
    private final ConfigManager configManager;
    // endregion

    // region Constructors
    public AuthenticationInterceptor(ConfigManager configManager, ObjectMapper objectMapper) {
        this.configManager = configManager;
        // ObjectMapper is not currently used in the interceptor but kept for future
        // extensibility
    }
    // endregion

    // region Intercept
    @Override
    @NotNull
    public Response intercept(Chain chain) throws IOException {
        Request originalRequest = chain.request();

        // Skip authentication for requests that already have merchant header
        if (originalRequest.header("merchant") != null) {
            return chain.proceed(originalRequest);
        }

        String publicKey = configManager.getPublicKey();
        String privateKey = configManager.getPrivateKey();

        // Extract request body as JSON string
        String jsonBody = "";
        RequestBody body = originalRequest.body();
        if (body != null) {
            Buffer buffer = new Buffer();
            body.writeTo(buffer);
            jsonBody = buffer.readUtf8();
        }

        // Generate signature
        String signature = SignatureGenerator.generateSignature(publicKey, jsonBody, privateKey);

        // Build new request with authentication headers
        Request authenticatedRequest = originalRequest.newBuilder()
                .addHeader("merchant", publicKey)
                .addHeader("signature", signature)
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json")
                .build();

        return chain.proceed(authenticatedRequest);
    }
    // endregion
}
