package in.rishh.junction.management.Repository;

import in.rishh.junction.management.entity.ApiRoutes;
import in.rishh.junction.management.entity.OrganizationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApiRouteRepository extends JpaRepository<ApiRoutes,Long> {

    boolean existsByOrganizationIdAndRouteId(Long organizationId, String routeId);
    List<ApiRoutes> findAllByOrganizationId(Long organizationId); // same as 'findByOrganizationId'. just indicates a collection using all
    Optional<ApiRoutes> findByIdAndOrganizationId(Long id, Long organizationId);

    List<ApiRoutes> findAllByActiveTrueAndOrganizationStatus(OrganizationStatus organizationStatus); // active is a field name and organization Status will be fetched using organization mapped field
}
