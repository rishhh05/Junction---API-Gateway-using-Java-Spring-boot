package in.rishh.junction.management.dto.responseDto;

import in.rishh.junction.management.entity.RouteConfigurationVersions;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class RouteVersionResponse {
    private Long id;
    private String routeId;
    private Long versionNumber;
    private String changeType;
    private String configurationSnapshot;
    private LocalDateTime createdAt;

    public static RouteVersionResponse from(RouteConfigurationVersions versions){
        return new RouteVersionResponse(
                versions.getId(),
                versions.getRouteId(),
                versions.getVersionNumber(),
                versions.getChangeType(),
                versions.getConfigurationSnapshot(),
                versions.getCreatedAt()
        );
    }
}
