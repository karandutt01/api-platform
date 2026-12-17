package in.coderarmy.gatekeeper.smart_gateway_service.client;

import in.coderarmy.gatekeeper.smart_gateway_service.dto.response.GatewayRouteConfig;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public class ManagementApiClient {

  private RestClient restClient;

  public ManagementApiClient(RestClient restClient){
    this.restClient = restClient;
  }

  public List<GatewayRouteConfig> fetchActiveRoutes(){

    List<GatewayRouteConfig> routes = restClient.get()
            .uri("/api/gateway/routes")
            .retrieve()
            .body(new ParameterizedTypeReference<>() {});

    return routes != null ? routes : List.of();
  }
}
