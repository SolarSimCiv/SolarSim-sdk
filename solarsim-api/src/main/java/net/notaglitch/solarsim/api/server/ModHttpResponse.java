package net.notaglitch.solarsim.api.server;

import java.util.Map;

public record ModHttpResponse(
        int statusCode,
        String body,
        Map<String, String> headers
) {
    public boolean isSuccess() {
        return statusCode >= 200 && statusCode < 300;
    }
}
