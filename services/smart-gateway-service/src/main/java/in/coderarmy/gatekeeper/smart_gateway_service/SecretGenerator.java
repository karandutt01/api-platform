package in.coderarmy.gatekeeper.smart_gateway_service;

import java.security.SecureRandom;
import java.util.Base64;

public class SecretGenerator {

  public static void main(String[] args){
    byte[] secret = new byte[32];

    SecureRandom secureRandom = new SecureRandom();
    secureRandom.nextBytes(secret);

    String encodedSecret = Base64.getEncoder().encodeToString(secret);
    System.out.println("Generated JWT Secret: " + encodedSecret);

  }
}
