package in.coderarmy.gatekeeper.smart_gateway_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.web.SecurityFilterChain;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception
    {
        httpSecurity.csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                ))
                .authorizeHttpRequests(
                        auth -> auth.anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(
                        Customizer.withDefaults()
                ));

        return httpSecurity.build();
    }

    @Bean
    public JwtDecoder jwtDecoder(@Value("${gateway.security.jwt.secret-base64}") String secretbase64,
                                 @Value("${gateway.security.jwt.issuer}") String issuer,
                                 @Value("${gateway.security.jwt.audience}") String audience){

        byte[] secretBytes = Base64.getDecoder().decode(secretbase64);

        if(secretBytes.length < 32){
            throw new IllegalArgumentException("JWT secret must contain at least 32 bytes");
        }

        SecretKey secretKey = new SecretKeySpec(secretBytes, "HmacSHA256");
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(secretKey).macAlgorithm(MacAlgorithm.HS256).build();

        // Expected issuer se issue hua hai.
        OAuth2TokenValidator<Jwt> issuerValidator = JwtValidators.createDefaultWithIssuer(issuer);

        // GateKeeper Gateway ke liye intended hai.
        OAuth2TokenValidator<Jwt> audienceValidator = jwt -> {

            if(jwt.getAudience().contains(audience)){
                return OAuth2TokenValidatorResult.success();
            }

            return OAuth2TokenValidatorResult.failure(new OAuth2Error(
                    "invalid_token",
                    "Required JWT audience is missing",
                    null)
            );
        };

        // Validate that organizationId exists in the JWT and is valid.
        OAuth2TokenValidator<Jwt> organizationValidator = jwt -> {
            Object organizationId = jwt.getClaim("organizationId");

            if(organizationId instanceof Number id){
                return OAuth2TokenValidatorResult.success();
            }

            return  OAuth2TokenValidatorResult.failure(
                    new OAuth2Error("invalid_token","Valid organizationId claim is required", null)
            );
        };


        OAuth2TokenValidator<Jwt> combinedValidator = new DelegatingOAuth2TokenValidator<>(
                        issuerValidator,
                        audienceValidator,
                        organizationValidator
                    );

        decoder.setJwtValidator(combinedValidator);

        return decoder;

    }
}
