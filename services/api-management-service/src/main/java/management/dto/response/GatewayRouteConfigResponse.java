package management.dto.request;

import org.springframework.http.HttpMethod;
import
import java.util.Set;

public class GatewayRouteConfigResponse {

  public record GatewayRouteConfigResponse(
          Long routeId,
          Long organizationId,
          String name,
          String path,
          String upstreamUrl,
          String rewritePath,
          Set<HttpMethod> methods,
          RouteStatus status
  ){

  }

}
