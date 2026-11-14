package in.rishh.junction.management.dto.responseDto;

import in.rishh.junction.management.entity.ManagementUser;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TenantAdminResponse {
    private Long adminId;
    private String username;
//    private String password;
    private Long organizationId;
//    private String role;
    private Boolean enabled;
//    private LocalDateTime createdAt;
//    private LocalDateTime updatedAt;

    public static TenantAdminResponse from(ManagementUser managementUsers){
        return new TenantAdminResponse(
                managementUsers.getId(),
                managementUsers.getUsername(),
                managementUsers.getOrganization().getId(),
                managementUsers.getEnabled()
        );
    }
}
