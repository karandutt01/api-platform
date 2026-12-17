package in.coderarmy.gatekeeper.smart_gateway_service.util;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;

public class JwtTokenGenerator {

  public static void main(String[] args) throws Exception {
    String secret = System.getenv("GATEWAY_JWT_SECRET_BASE64");

    if(secret == null || secret.isBlank()){
      throw new IllegalStateException("JWT secret environment variable is missing");
    }

    byte[] secretBytes = Base64.getDecoder().decode(secret);
    if (secretBytes.length < 32) {
      throw new IllegalArgumentException("JWT secret must contain at least 32 bytes");
    }

    Instant now = Instant.now();

    JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
            .subject("user101")
            .issuer("gatekeeper-auth")
            .audience("gatekeeper-gateway")
            .claim("organizationId", 1L)
            .claim("organizationSlug", "acme-corp")
            .claim("roles", List.of("ADMIN"))
            .issueTime(Date.from(now))
            .notBeforeTime(Date.from(now))
            .expirationTime(Date.from(now.plusSeconds(3600)))
            .build();


    SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256),claimsSet);
    signedJWT.sign(new MACSigner(secretBytes));

    System.out.println("Generated JWT:");
    System.out.println(signedJWT.serialize());
  }
}
