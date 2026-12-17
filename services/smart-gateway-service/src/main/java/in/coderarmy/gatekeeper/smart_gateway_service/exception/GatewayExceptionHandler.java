package in.coderarmy.gatekeeper.smart_gateway_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;

import java.net.SocketTimeoutException;
import java.util.Map;

@RestControllerAdvice
public class GatewayExceptionHandler {

  @ExceptionHandler(ResourceAccessException.class)
  public ResponseEntity<Map<String, String>> handleResourceException(ResourceAccessException exception){

    boolean timeout = hasSocketTimeoutCause(exception);

    HttpStatus status = timeout ? HttpStatus.GATEWAY_TIMEOUT : HttpStatus.BAD_GATEWAY;
    String error = timeout ? "Gateway Timeout" : "Bad Gateway";

    String message = timeout ? "Downstream service did not respond in time":
            "Unable to communicate with the downstream service";

    Map<String, String> errorResponse = Map.of(
            "error", error,
            "message", message
    );

    return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(errorResponse);
  }

  private boolean hasSocketTimeoutCause(Throwable exception) {
    // This function is tell what the cause for the exception.
    // Outer function: The outer exception tells us that HTTP resource access failed.

    Throwable current = exception;

    while (current != null) {
      if (current instanceof SocketTimeoutException) {
        return true;
      }
      current = current.getCause();
    }

    return false;
  }
}
