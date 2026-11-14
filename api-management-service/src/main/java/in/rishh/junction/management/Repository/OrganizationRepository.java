package in.rishh.junction.management.Repository;

import in.rishh.junction.management.entity.Organization;
import in.rishh.junction.management.entity.OrganizationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, Long> {
    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    boolean existsBySlugIgnoreCaseAndIdNot(String slug, Long id);

    boolean existsByNameIgnoreCase (String name);
    boolean existsBySlugIgnoreCase (String slug);

    List<Organization> findAllByStatusNot(OrganizationStatus organizationStatus); // find all records

    Optional<Organization> findByIdAndStatusNot(Long id, OrganizationStatus organizationStatus);
}
