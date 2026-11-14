package in.rishh.junction.management.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "management_users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ManagementUser {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String password;

    @ManyToOne(fetch = FetchType.LAZY) // think this annotation from perspective of current entity. many management users to one organization
    @JoinColumn(name = "organization_id") // could be nullabe for specific roles : PLATFORM_ADMIN, TENANT_ADMIN
    private Organization organization;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "role_id",nullable = false)
    private Role role;

    private Boolean enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
