package in.coderarmy.gatekeeper.smart_gateway_service.controller;

import in.coderarmy.gatekeeper.smart_gateway_service.security.AuthenticatedOrganizationProvider;
import in.coderarmy.gatekeeper.smart_gateway_service.service.GatewayService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

@RestController
@RequestMapping("/gateway")
public class GatewayController {

  private final GatewayService gatewayService;
  private final AuthenticatedOrganizationProvider authenticatedOrganizationProvider;

  private static final String GATEWAY_PREFIX = "/gateway";

  public GatewayController(GatewayService gatewayService,
                           AuthenticatedOrganizationProvider authenticatedOrganizationProvider){

    this.gatewayService = gatewayService;
    this.authenticatedOrganizationProvider = authenticatedOrganizationProvider;
  }

  @RequestMapping("/**")
  public ResponseEntity<byte[]> forwardRequest(HttpServletRequest request) throws IOException {

    // Get authenticated organization from JWT
    Long organizationId = authenticatedOrganizationProvider.OrganizationId();

    String method = request.getMethod();
    String requestUri = request.getRequestURI();
    String contextPath = request.getContextPath();

    String pathWithinApplication = requestUri.substring(contextPath.length());

    if(!pathWithinApplication.startsWith(GATEWAY_PREFIX + '/')){
      throw new IllegalArgumentException("Invalid Path");
    }

    String downstreamPath = pathWithinApplication.substring(GATEWAY_PREFIX.length());
    String query = request.getQueryString();
    byte[] requestBody = request.getInputStream().readAllBytes();

    HttpHeaders headers = extractHeaders(request);

    return gatewayService.forwardRequest(
            organizationId,
            HttpMethod.valueOf(request.getMethod()) ,
            downstreamPath,
            query,
            requestBody,
            headers
    );
  }

  public HttpHeaders extractHeaders(HttpServletRequest request){

    HttpHeaders headers = new HttpHeaders();

    Set<String> excludedHeaders = new HashSet<>(Set.of(
            "host",
            "connection",
            "keep-alive",
            "proxy-authenticate",
            "proxy-authorization",
            "te",
            "trailer",
            "transfer-encoding",
            "upgrade",
            "content-length"
    ));

    // Connection header can nominate additional hop-by-hop headers.
    // We iterate over them because we don't know beforehand which headers the client will send.
    Enumeration<String> connectionHeaders =
            request.getHeaders("Connection");

    while (connectionHeaders.hasMoreElements()) {
      String value = connectionHeaders.nextElement();

      for (String header : value.split(",")) {
        excludedHeaders.add(header.trim().toLowerCase(Locale.ROOT));
      }
    }

    Enumeration<String> headerNames = request.getHeaderNames();

    while (headerNames.hasMoreElements()) {

      String headerName = headerNames.nextElement();

      if (excludedHeaders.contains(
              headerName.toLowerCase(Locale.ROOT))) {
        continue;
      }

      Enumeration<String> headerValues =
              request.getHeaders(headerName);

      while (headerValues.hasMoreElements()) {
        headers.add(headerName, headerValues.nextElement());
      }
    }

    return headers;
  }
}


