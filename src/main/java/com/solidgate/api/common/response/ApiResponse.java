package com.solidgate.api.common.response;

import lombok.Getter;

/**
 * Generic wrapper for API responses to provide consistent error handling
 */

@Getter
public class ApiResponse<T> {

    // region Variables
    private final boolean success;
    private final T data;
    private final String errorCode;
    private final String errorMessage;
    private final int httpCode;
    private final RequestInfo requestInfo;
    // endregion

    // region Constructors
    private ApiResponse(boolean success, T data, String errorCode, String errorMessage, int httpCode,
            RequestInfo requestInfo) {
        this.success = success;
        this.data = data;
        this.errorCode = errorCode;
        this.errorMessage = errorMessage;
        this.httpCode = httpCode;
        this.requestInfo = requestInfo;
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(true, data, null, null, 200, null);
    }

    public static <T> ApiResponse<T> success(T data, int httpCode, RequestInfo requestInfo) {
        return new ApiResponse<>(true, data, null, null, httpCode, requestInfo);
    }

    public static <T> ApiResponse<T> error(String errorMessage) {
        return new ApiResponse<>(false, null, null, errorMessage, -1, null);
    }

    public static <T> ApiResponse<T> error(String errorMessage, int httpCode, RequestInfo requestInfo) {
        return new ApiResponse<>(false, null, null, errorMessage, httpCode, requestInfo);
    }

    public static <T> ApiResponse<T> error(String errorMessage, RequestInfo requestInfo) {
        return new ApiResponse<>(false, null, null, errorMessage, -1, requestInfo);
    }
    // endregion

    // region Getters
    public boolean isSuccess() {
        return success;
    }

    public boolean isError() {
        return !success;
    }

    /**
     * Gets data if successful, throws IllegalStateException if error
     * Use this if you prefer exception-based error handling
     */
    public T getDataOrThrow() {
        if (success) {
            return data;
        }

        StringBuilder errorDetails = new StringBuilder();
        errorDetails.append("API Error");

        // Add request information if available
        if (requestInfo != null) {
            String formattedRequest = requestInfo.format();
            if (!formattedRequest.isEmpty()) {
                errorDetails.append(" ").append(formattedRequest);
            }
        }

        // Add HTTP code if available
        if (httpCode > 0) {
            errorDetails.append(" (HTTP ").append(httpCode).append(")");
        }

        errorDetails.append(": ");

        // Add error message
        if (errorMessage != null && !errorMessage.trim().isEmpty()) {
            errorDetails.append(errorMessage);
        } else {
            errorDetails.append("Unknown error");
        }

        throw new IllegalStateException(errorDetails.toString());
    }

    /**
     * Gets data if successful, returns null if error
     * Use this if you prefer null-safe error handling
     */
    public T getDataOrNull() {
        return success ? data : null;
    }
    // endregion
}
