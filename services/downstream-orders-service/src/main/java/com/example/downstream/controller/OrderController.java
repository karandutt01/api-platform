package in.coderarmy.gatekeeper.smart_gateway_service.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

  @GetMapping("/${id}")
  public Map<String, Object> getOrder(@PathVariable Long orderId){
    return Map.of(
            "message", "Request successfully reached downstream service",
            "orderId", orderId,
            "service", "Orders API"
    );
  }
}
