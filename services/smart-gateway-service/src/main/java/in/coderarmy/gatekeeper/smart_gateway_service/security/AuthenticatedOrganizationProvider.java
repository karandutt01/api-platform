package in.coderarmy.gatekeeper.smart_gateway_service.security;

import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class AuthenticatedOrganizationProvider {

  public Long OrganizationId(){

    // Spring Security stores the current authenticated user's information in its Security Context.
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

    // This checks that the current authentication is JWT-based.
    if(!(authentication instanceof JwtAuthenticationToken jwtAuth)){
      throw new AuthenticationCredentialsNotFoundException("Authenticated JWT is not available");
    }

    // This retrieves the organization ID from the already-validated JWT.
    Object organizationId = jwtAuth.getToken().getClaim("organizationId");
    System.out.println("organizationId" + organizationId);

    if (!(organizationId instanceof Number id)) {
      throw new IllegalStateException("Valid organizationId claim is not available");
    }

    return id.longValue();
  }
}
