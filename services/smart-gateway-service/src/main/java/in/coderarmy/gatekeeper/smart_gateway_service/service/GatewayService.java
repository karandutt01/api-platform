package in.coderarmy.gatekeeper.smart_gateway_service.service;

import in.coderarmy.gatekeeper.smart_gateway_service.config.RestClientConfig;
import in.coderarmy.gatekeeper.smart_gateway_service.dto.response.GatewayRouteConfig;
import in.coderarmy.gatekeeper.smart_gateway_service.registry.RouteRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.net.http.HttpResponse;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GatewayService {

  private final RestClient restClient;
  private final String managementServiceUrl;
  private final RouteRegistry routeRegistry;

  public GatewayService(RestClient restClient, @Value("${gateway.management-service.url}") String managementServiceUrl,
                        RouteRegistry routeRegistry) {

    this.restClient = restClient;
    this.managementServiceUrl = managementServiceUrl;
    this.routeRegistry = routeRegistry;
  }

  public ResponseEntity<byte[]> forwardRequest(Long organizationId,
                                               HttpMethod method,
                                               String downstreamPath,
                                               String query,
                                               byte[] requestBody,
                                               HttpHeaders requestHeaders) {


    // 1. Find an ACTIVE route matching organization, path and method.
    Optional<GatewayRouteConfig> matchingRoute = routeRegistry.findMatchingRoute(
            organizationId,
            downstreamPath,
            method.name()
    );

    // 2. No exact route found: distinguish 404 from 405.
    if (matchingRoute.isEmpty()) {
      Set<String> methods = routeRegistry.getAllowedMethods(organizationId, downstreamPath);

      // Path does not exist for this organization.
      if (methods.isEmpty()) {
        return ResponseEntity.notFound().build();
      }

      // Path exists, but requested method is unsupported.
      HttpHeaders headers = new HttpHeaders();
      headers.setAllow(methods.stream().map(HttpMethod::valueOf).collect(Collectors.toSet()));

      return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).headers(headers).build();
    }

    // 3. A matching route exists.
    GatewayRouteConfig route = matchingRoute.get();

    // 4. Normalize the configured and incoming paths.
    String configuredPath = normalizePath(route.path());
    // configuredPath: 	/api/orders

    String incomingPath = normalizePath(downstreamPath);
    // incomingPath = /api/orders/101

    // 5. Extract the part of the incoming path not matched by the route.
    String remainingPath = incomingPath.substring(configuredPath.length());
    // remainingPath = "/101" First 11 characters are removed; the remaining suffix is retained.
    // /api/orders/101 -> /api/orders Matched prefix Remaining -> /101.
    /* Why do we need this?
        Because /api/orders is already represented by our configured rewrite path /internal/orders.
        We only need to append the extra /101, not repeat the original route prefix.
     */

    // 6. Resolve the rewrite path. route.rewritePath() = "/internal/orders"
    String rewritePath = route.rewritePath();

    if (rewritePath == null || rewritePath.isBlank()) {
      rewritePath = configuredPath;
    }

    String normalizedRewritePath = normalizePath(rewritePath);
    // normalizedRewritePath = "/internal/orders". Because rewrite paths might be configured in different formats:
    // Like: internal/orders, /internal/orders, /internal/orders/ in sab formats me aa skta hai.
    // We want a consistent format: /internal/orders


    // 7. Append the unmatched suffix to the rewrite path.
    String targetPath = normalizedRewritePath;

    if (!remainingPath.isEmpty()) {
      targetPath = normalizedRewritePath + remainingPath;
      // targetPath = "/internal/orders" + "/101"
    }

    // 8. Build the complete downstream URI.
    String baseUrl = route.upstreamUrl().replaceAll("/+$", "");
    // - /+ means one or more forward slashes.
    //- $ means end of the string.
    //- "" means replace the matched characters with nothing.
    // This removes trailing slashes, if present. http://localhost:9001/// becomes http://localhost:9001.

    String targetUri = baseUrl + targetPath;
    // baseUrl   = "http://localhost:9001"
    // targetPath = "/internal/orders/101"
    // targetUri = "http://localhost:9001/internal/orders/101"

    if (query != null && !query.isBlank()) {
      targetUri += "?" + query;
    }

    return restClient.method(method)
            .uri(URI.create(targetUri))
            // Forward allowed incoming headers
            .headers(headers -> headers.addAll(requestHeaders))
            .body(requestBody)
            .exchange((request, response) -> {

              byte[] responseBody = response.getBody().readAllBytes();

              HttpHeaders responseHeaders = new HttpHeaders();

              Set<String> excludedResponseHeaders = Set.of(
                      "connection",
                      "keep-alive",
                      "proxy-authenticate",
                      "proxy-authorization",
                      "te",
                      "trailer",
                      "transfer-encoding",
                      "upgrade",
                      "content-length"
              );

              HttpHeaders downstreamHeaders = response.getHeaders();

              downstreamHeaders.forEach((headerName, headerValues) -> {

                if (!excludedResponseHeaders.contains(headerName.toLowerCase(Locale.ROOT))) {

                  responseHeaders.put(headerName, headerValues);
                }
              });

              return ResponseEntity.status(response.getStatusCode()).headers(responseHeaders).body(responseBody);
            });
  }

  private String normalizePath(String path) {
    if (path == null || path.isBlank()) {
      return "/";
    }

    String normalized = path.startsWith("/") ? path : "/" + path;

    if (normalized.length() > 1 && normalized.endsWith("/")) {
      normalized = normalized.substring(0, normalized.length() - 1);
    }

    return normalized;
  }

}
