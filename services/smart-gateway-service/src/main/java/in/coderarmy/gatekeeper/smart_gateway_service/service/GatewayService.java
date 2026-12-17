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

import java.net.http.HttpResponse;
import java.util.Locale;
import java.util.Set;

@Service
public class GatewayService {

  private final RestClient restClient;
  private final String managementServiceUrl;
  private final RouteRegistry routeRegistry;

  public GatewayService(RestClient restClient,
                        @Value("${gateway.management-service.url}") String managementServiceUrl,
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


    // 1. Find matching route
    GatewayRouteConfig route = routeRegistry.findMatchingRoute(
            organizationId, downstreamPath,  method.name()
    ).orElseThrow(
            () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No matching route found")
    );

    String downstreamUri = downstreamPath;

    // 2. Resolve downstream path
    String targetPath = route.rewritePath();

    // 3. Build target URL
    String baseUrl = route.upstreamUrl().replaceAll("/+$", "");

    if (!targetPath.startsWith("/")) {
      targetPath = "/" + targetPath;
    }

    String targetUri = baseUrl + targetPath;

    if (query != null && !query.isBlank()) {
      targetUri += "?" + query;
    }

    if (targetPath == null || targetPath.isBlank()) {
      targetPath = downstreamPath;
    }

    return restClient.method(method)
      .uri(downstreamUri)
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

          if (!excludedResponseHeaders.contains(
                  headerName.toLowerCase(Locale.ROOT))) {

            responseHeaders.put(headerName, headerValues);
          }
        });

          return ResponseEntity.status(response.getStatusCode())
                  .headers(downstreamHeaders)
                  .body(responseBody);
      });
  }

}
