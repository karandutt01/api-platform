package management.repository;

import management.entity.ApiRoute;
import management.enums.HttpMethod;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface ApiRouteRepository extends JpaRepository<ApiRoute, Long> {

    List<ApiRoute> findAllByOrganization_IdAndDeletedAtIsNull(Long organizationId);

    Optional<ApiRoute> findByIdAndDeletedAtIsNull(Long id);

    @Query("""
        SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM ApiRoute r
        JOIN r.methods m
        WHERE r.organization.id = :organizationId
        AND r.path = :path
        AND r.deletedAt IS NULL
        AND m IN :methods
    """)

    /* SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END :
    Count how many matching API routes exist. If at least one exists, return true; otherwise, return false*/

    /* WHERE r.organization_id == :organizationId -> :organizationId is a named parameter.Its value will come from the repository method argument. */
    /* r.path = :path -> This checks whether the existing route has exactly the same path as the requested route. */
    /* AND m IN :methods -> This checks whether an existing route has at least one HTTP method that is also present in our new request. */

    /* Why do we need a Boolean?
       Because we don't need the actual route details. We only need to know whether a conflicting route exists.*/
    boolean existsConflictingRoute(@Param("organizationId") Long organizationId,
                                    @Param ("path") String path,
                                    @Param ("methods")Set<HttpMethod> methods);
}
