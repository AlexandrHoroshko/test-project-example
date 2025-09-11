package com.solidgate.api.common.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.solidgate.api.common.response.ApiResponse;
import com.solidgate.api.common.response.RequestInfo;
import com.solidgate.config.ConfigManager;
import retrofit2.Call;
import retrofit2.Response;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;

public abstract class BaseApiClient {

    // region Constants
    private static final String ERROR_FIELD = "error";
    private static final String MESSAGE_FIELD = "message";
    private static final String MESSAGES_FIELD = "messages";
    private static final String CODE_FIELD = "code";
    // endregion

    // region Variables
    protected final ConfigManager configManager;
    protected final ObjectMapper objectMapper;
    // endregion

    // region Constructors
    protected BaseApiClient(ConfigManager configManager, ObjectMapper objectMapper) {
        this.configManager = configManager;
        this.objectMapper = objectMapper;
    }
    // endregion

    // region Execute Call
    protected <T> ApiResponse<T> executeCall(Call<T> call) {
        RequestInfo requestInfo = RequestInfo.fromCall(call);

        try {
            Response<T> response = call.execute();

            if (response.isSuccessful() && response.body() != null) {
                // Check if response body contains an error even with 200 status
                if (hasErrorInBody(response.body())) {
                    String errorMessage = extractErrorMessage(response.body());
                    return ApiResponse.error(errorMessage, response.code(), requestInfo);
                }
                return ApiResponse.success(response.body(), response.code(), requestInfo);
            } else {
                String errorMessage = response.errorBody() != null
                        ? response.errorBody().string()
                        : response.message();
                return ApiResponse.error(errorMessage, response.code(), requestInfo);
            }
        } catch (IOException e) {
            return ApiResponse.error("Network error: " + e.getMessage(), requestInfo);
        }
    }

    protected <T> CompletableFuture<ApiResponse<T>> executeCallAsync(Call<T> call) {
        RequestInfo requestInfo = RequestInfo.fromCall(call);

        CompletableFuture<ApiResponse<T>> future = new CompletableFuture<>();

        call.enqueue(new retrofit2.Callback<T>() {
            @Override
            public void onResponse(Call<T> call, Response<T> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Check if response body contains an error even with 200 status
                    if (hasErrorInBody(response.body())) {
                        String errorMessage = extractErrorMessage(response.body());
                        future.complete(ApiResponse.error(errorMessage, response.code(), requestInfo));
                    } else {
                        future.complete(ApiResponse.success(response.body(), response.code(), requestInfo));
                    }
                } else {
                    try {
                        String errorMessage = response.errorBody() != null
                                ? response.errorBody().string()
                                : response.message();
                        future.complete(ApiResponse.error(errorMessage, response.code(), requestInfo));
                    } catch (IOException e) {
                        future.complete(
                                ApiResponse.error("Error reading error response: " + e.getMessage(), requestInfo));
                    }
                }
            }

            @Override
            public void onFailure(Call<T> call, Throwable t) {
                future.complete(ApiResponse.error("Network error: " + t.getMessage(), requestInfo));
            }
        });

        return future;
    }
    // endregion

    // region Error Detection
    /**
     * Checks if the response body contains an error field indicating a business
     * logic error
     * even when HTTP status is 200
     */
    protected <T> boolean hasErrorInBody(T responseBody) {
        if (responseBody == null) {
            return false;
        }

        try {
            // Convert response to JsonNode to check for error fields
            JsonNode jsonNode = objectMapper.valueToTree(responseBody);

            // Check for common error field patterns
            return jsonNode.has(ERROR_FIELD) && !jsonNode.get(ERROR_FIELD).isNull();
        } catch (Exception e) {
            // If we can't parse as JSON or check for errors, assume no error
            return false;
        }
    }

    protected <T> String extractErrorMessage(T responseBody) {
        if (responseBody == null) {
            return "Unknown error";
        }

        try {
            JsonNode jsonNode = objectMapper.valueToTree(responseBody);
            JsonNode errorNode = jsonNode.get(ERROR_FIELD);

            if (errorNode == null || errorNode.isNull()) {
                return "Unknown error in response body";
            }

            return extractErrorFromNode(errorNode);
        } catch (Exception e) {
            return "Error parsing response: " + e.getMessage();
        }
    }

    private String extractErrorFromNode(JsonNode errorNode) {
        StringBuilder errorInfo = new StringBuilder();

        // Add error code if present
        if (errorNode.has(CODE_FIELD)) {
            errorInfo.append("Error code: ").append(errorNode.get(CODE_FIELD).asText());
        }

        // Add messages if present
        if (errorNode.has(MESSAGES_FIELD)) {
            JsonNode messagesNode = errorNode.get(MESSAGES_FIELD);
            if (messagesNode.isArray() && !messagesNode.isEmpty()) {
                String messages = extractMessagesFromArray(messagesNode);
                if (!messages.isEmpty()) {
                    if (errorInfo.length() > 0) {
                        errorInfo.append(" - ");
                    }
                    errorInfo.append(messages);
                }
            }
        } else if (errorNode.has(MESSAGE_FIELD)) {
            String message = errorNode.get(MESSAGE_FIELD).asText();
            if (!message.isEmpty()) {
                if (errorInfo.length() > 0) {
                    errorInfo.append(" - ");
                }
                errorInfo.append(message);
            }
        }

        // If we have any error information, return it
        if (errorInfo.length() > 0) {
            return errorInfo.toString();
        }

        return "Unknown error in response body";
    }

    private String extractMessagesFromArray(JsonNode messagesArray) {
        StringBuilder messages = new StringBuilder();
        for (JsonNode msg : messagesArray) {
            if (messages.length() > 0) {
                messages.append("; ");
            }
            messages.append(msg.asText());
        }
        return messages.toString();
    }
    // endregion
}
