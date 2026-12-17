package in.coderarmy.gatekeeper.smart_gateway_service.config;

import in.coderarmy.gatekeeper.smart_gateway_service.client.ManagementApiClient;
import in.coderarmy.gatekeeper.smart_gateway_service.dto.response.GatewayRouteConfig;
import in.coderarmy.gatekeeper.smart_gateway_service.registry.RouteRegistry;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RouteConfigLoader implements ApplicationRunner {

  private final ManagementApiClient managementApiClient;
  private final RouteRegistry routeRegistry;

  public RouteConfigLoader(ManagementApiClient managementApiClient,
                           RouteRegistry routeRegistry){

    this.managementApiClient = managementApiClient;
    this.routeRegistry = routeRegistry;
  }

  @Override
  public void run(ApplicationArguments args){

    System.out.println(
            "JWT secret environment variable available: "
                    + (System.getenv("GATEWAY_JWT_SECRET_BASE64"))
    );

    List<GatewayRouteConfig> activeRoutes = managementApiClient.fetchActiveRoutes();
    System.out.println("Fetched routes: " + activeRoutes.size());

    routeRegistry.updateRoutes(activeRoutes);

    System.out.println("Routes successfully loaded into RouteRegistry");
    System.out.println("Loaded " + activeRoutes.size() + " routes into RouteRegistry");
  }
}
