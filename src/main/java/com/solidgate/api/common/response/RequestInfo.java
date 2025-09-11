package com.solidgate.api.common.response;

import lombok.Getter;

/**
 * Encapsulates HTTP request information for error reporting
 */
@Getter
public class RequestInfo {

    private final String method;
    private final String url;

    public RequestInfo(String method, String url) {
        this.method = method;
        this.url = url;
    }

    public static RequestInfo fromCall(retrofit2.Call<?> call) {
        if (call == null || call.request() == null) {
            return null;
        }

        String method = call.request().method();
        String url = call.request().url().toString();
        return new RequestInfo(method, url);
    }

    public String format() {
        if (method == null && url == null) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("[");

        if (method != null) {
            sb.append(method);
        }

        if (url != null) {
            if (method != null) {
                sb.append(" ");
            }
            sb.append(url);
        }

        sb.append("]");
        return sb.toString();
    }
}
