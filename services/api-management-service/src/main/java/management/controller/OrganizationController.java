package management.controller;

import jakarta.validation.Valid;
import management.dto.request.CreateOrganizationRequest;
import management.dto.response.OrganizationResponse;
import management.entity.Organization;
import management.service.OrganizationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/organizations")
public class OrganizationController {


    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    @PostMapping
    public ResponseEntity<OrganizationResponse> createOrganization(
            @Valid @RequestBody CreateOrganizationRequest organizationRequest) {

        Organization organization = organizationService.create(
                organizationRequest.getName(), organizationRequest.getSlug()
        );

        OrganizationResponse response = OrganizationResponse.from(organization);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
