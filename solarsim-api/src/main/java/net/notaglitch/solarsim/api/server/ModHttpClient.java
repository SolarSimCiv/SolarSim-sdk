package net.notaglitch.solarsim.api.server;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Host-allowlisted outbound HTTP client available ONLY on Dedicated Servers when an administrator
 * explicitly configures {@code mods.allowed_http_hosts} in {@code settings.yml}.
 */
public interface ModHttpClient {
    boolean isHostAllowed(String host);
    CompletableFuture<ModHttpResponse> get(String url, Map<String, String> headers);
    CompletableFuture<ModHttpResponse> post(String url, String contentType, String body, Map<String, String> headers);
}
