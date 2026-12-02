package in.rishh.junction.management.Repository;

import in.rishh.junction.management.entity.RouteConfigurationVersions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RouteConfigurationVersionsRepository extends JpaRepository<RouteConfigurationVersions,Long> {
    List<RouteConfigurationVersions> findAllByOrganizationIdAndRouteIdOrderByVersionNumberDesc(Long orgId,String routeId);
}
