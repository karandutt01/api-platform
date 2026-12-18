package in.coderarmy.gatekeeper.smart_gateway_service.dto.response;

import java.util.Set;

public record GatewayRouteConfig(
        Long routeId,
        Long organizationId,
        String name,
        String path,
        String upstreamUrl,
        String rewritePath,
        Set<String> methods,
        String status
) {

}
