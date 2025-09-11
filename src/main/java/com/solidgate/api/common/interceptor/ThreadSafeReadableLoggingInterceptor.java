package com.solidgate.api.common.interceptor;

import okhttp3.*;
import okio.Buffer;
import okio.BufferedSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe OkHttp interceptor that provides human-readable HTTP
 * request/response
 * logging with better formatting and structure, optimized for multithreading
 * scenarios
 */
public class ThreadSafeReadableLoggingInterceptor implements Interceptor {

    private static final Logger logger = LoggerFactory.getLogger(ThreadSafeReadableLoggingInterceptor.class);
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    // Thread-safe request counter for correlation
    private static final AtomicLong requestCounter = new AtomicLong(0);

    // ANSI color codes for better readability in console
    private static final String BLUE = "\u001B[34m";
    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN = "\u001B[36m";
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";

    // Constants for repeated strings
    private static final String HEADER_SEPARATOR = "] ───";
    private static final String FOOTER_SEPARATOR = "└────────────────────────────────────────────────";

    // Maximum body size to log (to prevent memory issues with large responses)
    private static final long MAX_BODY_SIZE = 64 * 1024; // 64KB

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        long requestId = requestCounter.incrementAndGet();

        // Log request
        logRequest(request, requestId);

        // Execute request and measure time
        long startTime = System.nanoTime();
        Response response;
        try {
            response = chain.proceed(request);
        } catch (Exception e) {
            long endTime = System.nanoTime();
            double duration = (endTime - startTime) / 1_000_000.0;
            logError(request, e, duration, requestId);
            throw e;
        }
        long endTime = System.nanoTime();
        double duration = (endTime - startTime) / 1_000_000.0;

        // Log response and return potentially modified response
        return logResponse(request, response, duration, requestId);
    }

    private void logRequest(Request request, long requestId) {
        if (!logger.isInfoEnabled()) {
            return;
        }

        StringBuilder sb = new StringBuilder(512); // Pre-allocate reasonable size
        String timestamp = LocalDateTime.now().format(TIME_FORMAT);
        String threadName = Thread.currentThread().getName();

        // Request header with thread and request ID
        sb.append("\n").append(BOLD).append(BLUE)
                .append("┌─── HTTP REQUEST [").append(timestamp).append(" | Thread: ").append(threadName)
                .append(" | ID: ").append(requestId).append(HEADER_SEPARATOR).append(RESET);
        sb.append("\n").append(BLUE).append("│ ").append(BOLD)
                .append(request.method()).append(" ").append(request.url()).append(RESET);

        // Request headers (filter sensitive ones)
        Headers headers = request.headers();
        if (headers.size() > 0) {
            sb.append("\n").append(BLUE).append("│ ").append(CYAN).append("Headers:").append(RESET);
            for (int i = 0; i < headers.size(); i++) {
                String name = headers.name(i);
                String value = headers.value(i);
                // Mask sensitive headers
                if (isSensitiveHeader(name)) {
                    value = maskSensitiveValue(value);
                }
                sb.append("\n").append(BLUE).append("│   ").append(name).append(": ").append(value).append(RESET);
            }
        }

        // Request body (with size limiting)
        RequestBody requestBody = request.body();
        if (requestBody != null) {
            sb.append("\n").append(BLUE).append("│ ").append(CYAN).append("Request Body:").append(RESET);
            try {
                String body = getRequestBodyAsString(requestBody);
                if (body != null) {
                    if (isJsonContent(requestBody.contentType())) {
                        body = formatJson(body);
                    }
                    sb.append("\n").append(BLUE).append("│   ").append(body).append(RESET);
                } else {
                    sb.append("\n").append(BLUE).append("│   ").append("[Body too large or not text-based]")
                            .append(RESET);
                }
            } catch (Exception e) {
                sb.append("\n").append(BLUE).append("│   ").append(RED)
                        .append("Error reading request body: ").append(e.getMessage()).append(RESET);
            }
        }

        sb.append("\n").append(BLUE).append(FOOTER_SEPARATOR).append(RESET);
        logger.info(sb.toString());
    }

    private Response logResponse(Request request, Response response, double duration, long requestId) {
        if (!logger.isInfoEnabled()) {
            return response;
        }

        StringBuilder sb = new StringBuilder(512);
        String timestamp = LocalDateTime.now().format(TIME_FORMAT);
        String threadName = Thread.currentThread().getName();

        // Response header with status color coding
        String statusColor = getStatusColor(response.code());
        sb.append("\n").append(BOLD).append(GREEN)
                .append("┌─── HTTP RESPONSE [").append(timestamp).append(" | Thread: ").append(threadName)
                .append(" | ID: ").append(requestId).append(HEADER_SEPARATOR).append(RESET);
        sb.append("\n").append(GREEN).append("│ ").append(statusColor).append(BOLD)
                .append(response.code()).append(" ").append(response.message()).append(RESET);
        sb.append("\n").append(GREEN).append("│ ").append(YELLOW)
                .append("Duration: ").append(String.format("%.2f ms", duration)).append(RESET);
        sb.append("\n").append(GREEN).append("│ ").append(CYAN)
                .append("URL: ").append(request.url()).append(RESET);

        // Response headers (only show important ones)
        Headers headers = response.headers();
        sb.append("\n").append(GREEN).append("│ ").append(CYAN).append("Important Headers:").append(RESET);
        String[] importantHeaders = { "content-type", "content-length", "date", "x-cache", "x-robots-tag" };
        for (String headerName : importantHeaders) {
            String value = headers.get(headerName);
            if (value != null) {
                sb.append("\n").append(GREEN).append("│   ").append(headerName)
                        .append(": ").append(value).append(RESET);
            }
        }

        // Response body handling - Thread-safe approach
        ResponseBody responseBody = response.body();
        Response modifiedResponse = response;
        if (responseBody != null) {
            sb.append("\n").append(GREEN).append("│ ").append(CYAN).append("Response Body:").append(RESET);

            try {
                // Check content length before reading
                long contentLength = responseBody.contentLength();
                if (contentLength > MAX_BODY_SIZE) {
                    sb.append("\n").append(GREEN).append("│   ")
                            .append("[Body too large (").append(contentLength).append(" bytes) - not logged]")
                            .append(RESET);
                } else {
                    // Thread-safe body reading using Buffer
                    BufferedSource source = responseBody.source();
                    source.request(Long.MAX_VALUE); // Request entire body
                    Buffer buffer = source.getBuffer().clone(); // Clone to avoid consuming original

                    String body = buffer.readUtf8();
                    if (isJsonContent(responseBody.contentType())) {
                        body = formatJson(body);
                    }
                    sb.append("\n").append(GREEN).append("│   ").append(body).append(RESET);
                }
            } catch (Exception e) {
                sb.append("\n").append(GREEN).append("│   ").append(RED)
                        .append("Error reading response body: ").append(e.getMessage()).append(RESET);
            }
        }

        sb.append("\n").append(GREEN).append(FOOTER_SEPARATOR).append(RESET).append("\n");
        logger.info(sb.toString());

        return modifiedResponse;
    }

    private void logError(Request request, Exception error, double duration, long requestId) {
        if (!logger.isErrorEnabled()) {
            return;
        }

        StringBuilder sb = new StringBuilder(256);
        String timestamp = LocalDateTime.now().format(TIME_FORMAT);
        String threadName = Thread.currentThread().getName();

        sb.append("\n").append(BOLD).append(RED)
                .append("┌─── HTTP ERROR [").append(timestamp).append(" | Thread: ").append(threadName)
                .append(" | ID: ").append(requestId).append(HEADER_SEPARATOR).append(RESET);
        sb.append("\n").append(RED).append("│ ").append(BOLD).append("FAILED: ")
                .append(request.method()).append(" ").append(request.url()).append(RESET);
        sb.append("\n").append(RED).append("│ ").append(YELLOW)
                .append("Duration: ").append(String.format("%.2f ms", duration)).append(RESET);
        sb.append("\n").append(RED).append("│ ").append(CYAN)
                .append("Error: ").append(error.getMessage()).append(RESET);
        sb.append("\n").append(RED).append(FOOTER_SEPARATOR).append(RESET).append("\n");

        logger.error(sb.toString());
    }

    private String getRequestBodyAsString(RequestBody body) throws IOException {
        if (body.contentLength() > MAX_BODY_SIZE) {
            return null; // Don't log large bodies
        }

        Buffer buffer = new Buffer();
        body.writeTo(buffer);
        return buffer.readUtf8();
    }

    private boolean isSensitiveHeader(String headerName) {
        String lower = headerName.toLowerCase();
        return lower.contains("signature") ||
                lower.contains("authorization") ||
                lower.contains("cookie") ||
                lower.contains("token") ||
                lower.contains("key");
    }

    private String getStatusColor(int statusCode) {
        if (statusCode >= 200 && statusCode < 300) {
            return GREEN;
        } else if (statusCode >= 300 && statusCode < 400) {
            return YELLOW;
        } else {
            return RED;
        }
    }

    private boolean isJsonContent(MediaType contentType) {
        return contentType != null && "application".equals(contentType.type()) &&
                contentType.subtype().toLowerCase().contains("json");
    }

    private String formatJson(String json) {
        if (json == null || json.trim().isEmpty()) {
            return json;
        }

        try {
            // Simple JSON formatting - add newlines and indentation
            StringBuilder formatted = new StringBuilder(json.length() * 2);
            int indent = 0;
            boolean inQuotes = false;
            char prevChar = 0;

            for (char c : json.toCharArray()) {
                if (c == '"' && prevChar != '\\') {
                    inQuotes = !inQuotes;
                }

                if (!inQuotes) {
                    switch (c) {
                        case '{':
                        case '[':
                            formatted.append(c).append('\n').append("  ".repeat(++indent));
                            break;
                        case '}':
                        case ']':
                            formatted.append('\n').append("  ".repeat(--indent)).append(c);
                            break;
                        case ',':
                            formatted.append(c).append('\n').append("  ".repeat(indent));
                            break;
                        default:
                            formatted.append(c);
                            break;
                    }
                } else {
                    formatted.append(c);
                }
                prevChar = c;
            }
            return formatted.toString();
        } catch (Exception e) {
            // If formatting fails, return original
            return json;
        }
    }

    private String maskSensitiveValue(String value) {
        if (value == null || value.length() <= 8) {
            return "***";
        }
        return value.substring(0, 4) + "***" + value.substring(value.length() - 4);
    }
}
