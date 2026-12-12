package management.controller;

import jakarta.validation.Valid;
import management.dto.request.CreateApiRouteRequest;
import management.dto.response.ApiRouteResponse;
import management.entity.ApiRoute;
import management.service.ApiRouteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/organizations")
public class ApiRouteController {

    private final ApiRouteService apiRouteService;

    public ApiRouteController(ApiRouteService apiRouteService){
        this.apiRouteService = apiRouteService;
    }

    @PostMapping("/{organizationId}/routes")
    public ResponseEntity<ApiRouteResponse> create(@PathVariable Long organizationId,
                                                   @Valid @RequestBody CreateApiRouteRequest request){
        ApiRouteResponse apiRouteResponse = apiRouteService.createRoute(organizationId, request);
        return ResponseEntity.ok(apiRouteResponse);
    }
}
