package in.coderarmy.gatekeeper.smart_gateway_service.registry;

import in.coderarmy.gatekeeper.smart_gateway_service.dto.response.GatewayRouteConfig;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class RouteRegistry {

  private final AtomicReference<List<GatewayRouteConfig>> routes = new AtomicReference<>(List.of());

  public void updateRoutes(List<GatewayRouteConfig> newRoutes){
    routes.set(List.copyOf(newRoutes));
  }

  public List<GatewayRouteConfig> getRoutes(){
    return routes.get();
  }

  public Optional<GatewayRouteConfig> findMatchingRoute(Long organizationId, String path,
                                                        String method){

    return routes.get()
            .stream()
            .filter(route -> route.organizationId().equals(organizationId))
            .filter(route -> route.path().equals(path))
            .filter(route -> "Active".equalsIgnoreCase(route.status()))
            .filter(route -> route.methods().stream()
                    .anyMatch(methods -> methods.equalsIgnoreCase(method)))
            .findFirst();

  }
}
