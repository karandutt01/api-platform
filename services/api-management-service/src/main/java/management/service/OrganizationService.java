package management.service;

import management.exception.OrganizationAlreadyExistsException;
import org.springframework.transaction.annotation.Transactional;
import management.entity.Organization;
import management.repository.OrganizationRepository;
import org.springframework.stereotype.Service;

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
}
