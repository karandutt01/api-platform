package management.controller;

import jakarta.validation.Valid;
import management.dto.request.CreateOrganizationRequest;
import management.dto.request.UpdateOrganizationRequest;
import management.dto.response.OrganizationResponse;
import management.entity.Organization;
import management.service.OrganizationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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

    @GetMapping()
    public ResponseEntity<List<OrganizationResponse>> getAllOrganizations(){

        List<OrganizationResponse> organizationList = organizationService.getAll();
        return ResponseEntity.ok(organizationList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrganizationResponse> getById(@PathVariable Long id){
        OrganizationResponse response = organizationService.getOrganizationById(id);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrganizationResponse> update(@PathVariable Long id,
                                                       @Valid @RequestBody UpdateOrganizationRequest organization){
        OrganizationResponse response = organizationService.updateOrganization(id, organization);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        organizationService.deleteOrganizationById(id);
        return ResponseEntity.noContent().build();
    }
}
