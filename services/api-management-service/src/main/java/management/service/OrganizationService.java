package management.service;

import management.dto.request.UpdateOrganizationRequest;
import management.dto.response.OrganizationResponse;
import management.exception.OrganizationAlreadyExistsException;
import management.exception.OrganizationNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import management.entity.Organization;
import management.repository.OrganizationRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrganizationService {

    private final OrganizationRepository orgRepository;

    public OrganizationService(OrganizationRepository orgRepository){
        this.orgRepository = orgRepository;
    }

    @Transactional
    public Organization create(String name, String slug){

        if(orgRepository.existsBySlug(slug)){
            throw new OrganizationAlreadyExistsException("Organization slug already exists");
        }

        Organization organization = new Organization();
        organization.setSlug(slug);
        organization.setName(name);

        return orgRepository.save(organization);
    }

    @Transactional
    public List<OrganizationResponse> getAll(){
        return orgRepository.findAllByDeletedAtIsNull()
                .stream()
                .map(organization -> OrganizationResponse.from(organization))
                //.map(OrganizationResponse::from) // same method as map but in shorthand known as method resolution ;:
                .toList();

    }

    @Transactional
    public OrganizationResponse getOrganizationById(Long id){

        Organization organization = orgRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new OrganizationNotFoundException("Organization not found"));

        return OrganizationResponse.from(organization);
    }

    @Transactional
    public OrganizationResponse updateOrganization(Long id, UpdateOrganizationRequest request){

        Organization org = orgRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new OrganizationNotFoundException("organization not found"));

        org.setName(request.getName());
        return OrganizationResponse.from(org);
    }

    @Transactional
    public void deleteOrganizationById(Long id){
        Organization org =  orgRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new OrganizationNotFoundException("Organization not found with id: " + id));

        org.setDeletedAt(LocalDateTime.now());
    }
}
