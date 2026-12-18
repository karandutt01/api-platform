package in.coderarmy.gatekeeper.smart_gateway_service.registry;

import in.coderarmy.gatekeeper.smart_gateway_service.dto.response.GatewayRouteConfig;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class RouteRegistry {

  private final AtomicReference<List<GatewayRouteConfig>> routes = new AtomicReference<>(List.of());

  public void updateRoutes(List<GatewayRouteConfig> newRoutes) {
    routes.set(List.copyOf(newRoutes));
  }

  public List<GatewayRouteConfig> getRoutes() {
    return routes.get();
  }

  public Optional<GatewayRouteConfig> findMatchingRoute(
          Long organizationId,
          String path,
          String method) {

    Optional<GatewayRouteConfig> bestRoute = findBestMatchingRoute(organizationId, path);

    if (bestRoute.isEmpty()) {
      return Optional.empty();
    }

    GatewayRouteConfig route = bestRoute.get();

    boolean methodAllowed = route.methods().stream().anyMatch(allowedMethod -> allowedMethod.equalsIgnoreCase(method));
    return methodAllowed ? bestRoute : Optional.empty();
  }

  public Set<String> getAllowedMethods(Long organizationId, String path) {
    return findBestMatchingRoute(organizationId, path)
            .map(route -> Set.copyOf(route.methods()))
            .orElse(Set.of());
  }

  private Optional<GatewayRouteConfig> findBestMatchingRoute(Long organizationId,String requestPath) {
    System.out.println("organizationIddddddd" + organizationId);
    return routes.get().stream()
            .filter(route ->
                    route.organizationId().equals(organizationId))
            .filter(route ->
                    "ACTIVE".equalsIgnoreCase(route.status()))
            .filter(route ->
                    matchesPathPrefix(route.path(), requestPath))
            .max(Comparator.comparingInt(route ->
                    normalizePath(route.path()).length()));
  }

  private boolean matchesPathPrefix(String routePath, String requestPath) {
    String normalizedRoutePath = normalizePath(routePath);
    String normalizedRequestPath = normalizePath(requestPath);

    if (normalizedRoutePath.equals("/")) {
      return true;
    }

    return normalizedRequestPath.equals(normalizedRoutePath)
            || normalizedRequestPath.startsWith(normalizedRoutePath + "/");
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