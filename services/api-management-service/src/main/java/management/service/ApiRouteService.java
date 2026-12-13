package management.service;

import management.dto.request.CreateApiRouteRequest;
import management.dto.response.ApiRouteResponse;
import management.entity.ApiRoute;
import management.entity.Organization;
import management.exception.ApiAlreadyExistsException;
import management.exception.OrganizationNotFoundException;
import management.repository.ApiRouteRepository;
import management.repository.OrganizationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ApiRouteService {

    private final ApiRouteRepository apiRouteRepository;
    private final OrganizationRepository organizationRepository;

    public ApiRouteService(ApiRouteRepository apiRouteRepository,
                           OrganizationRepository organizationRepository){

        this.apiRouteRepository = apiRouteRepository;
        this.organizationRepository = organizationRepository;
    }


    @Transactional
    public ApiRouteResponse createRoute(Long organizationId, CreateApiRouteRequest request){

        // Find active organization
        Organization organization = organizationRepository.findByIdAndDeletedAtIsNull(organizationId)
                .orElseThrow(() -> new OrganizationNotFoundException("Organization not found"));

        // Check whether conflicting route exists
        boolean conflictExists = apiRouteRepository.existsConflictingRoute(
                organizationId,
                request.getPath(),
                request.getMethods()
        );

        if(conflictExists){
            throw new ApiAlreadyExistsException("An API route already exists for path: "
                    + request.getPath()
                    + " with overlapping HTTP methods: "
                    + request.getMethods());
        }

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

    @Transactional
    public List<ApiRoute> getListing(Long organizationId){

        Organization organization = organizationRepository.findByIdAndDeletedAtIsNull(organizationId)
                .orElseThrow(() -> new OrganizationNotFoundException("Organization not found"));

        List<ApiRoute> apiRoutesList = apiRouteRepository.findAllByOrganization_IdAndDeletedAtIsNull(organizationId);
        return apiRoutesList;
    }
}
