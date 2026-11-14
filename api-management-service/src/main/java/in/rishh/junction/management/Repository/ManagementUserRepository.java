package in.rishh.junction.management.Repository;

import in.rishh.junction.management.entity.ManagementUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ManagementUserRepository extends JpaRepository<ManagementUser,Long> {
    Optional<ManagementUser> findByUsername(String username);

    boolean existsByUsername(String username);
    boolean existsByUsernameAndIdNot(String username, Long id);
    Optional<ManagementUser> findByOrganizationId(Long organizationId);
}
