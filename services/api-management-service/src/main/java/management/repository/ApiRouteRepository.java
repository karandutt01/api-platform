package management.repository;

import management.entity.ApiRoute;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface ApiRouteRepository extends JpaRepository<ApiRoute, Long> {

    List<ApiRoute> findAllByOrganization_IdAndDeletedAtIsNull(Long organizationId);

    Optional<ApiRoute> findByIdAndDeletedAtIsNull(Long id);
}
