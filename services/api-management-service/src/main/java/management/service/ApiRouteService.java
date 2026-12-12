package management.service;

import management.dto.request.CreateApiRouteRequest;
import management.dto.response.ApiRouteResponse;
import management.entity.ApiRoute;
import management.entity.Organization;
import management.exception.OrganizationNotFoundException;
import management.repository.ApiRouteRepository;
import management.repository.OrganizationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApiRouteService {

    private ApiRouteRepository apiRouteRepository;
    private OrganizationRepository organizationRepository;

    public ApiRouteService(ApiRouteRepository apiRouteRepository,
                           OrganizationRepository organizationRepository){

        this.apiRouteRepository = apiRouteRepository;
        this.organizationRepository = organizationRepository;
    }


    @Transactional
    public ApiRouteResponse createRoute(Long organizationId, CreateApiRouteRequest request){
         Organization organization = organizationRepository.findByIdAndDeletedAtIsNull(organizationId)
                .orElseThrow(() -> new OrganizationNotFoundException("Organization not found"));

        ApiRoute apiRoute = new ApiRoute();

        apiRoute.setOrganization(organization);
        apiRoute.setName(request.getName());
        apiRoute.setPath(request.getPath());
        apiRoute.setUpstreamUrl(request.getUpstreamUrl());
        apiRoute.setRewritePath(request.getRewritePath());
        apiRoute.setMethods(request.getMethods());

        ApiRoute savedRoute = apiRouteRepository.save(apiRoute);
        return  ApiRouteResponse.from(savedRoute);
    }
}
