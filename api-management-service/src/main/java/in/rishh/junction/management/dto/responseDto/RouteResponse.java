package in.rishh.junction.management.dto.responseDto;

import in.rishh.junction.management.dto.requestDto.RouteRequest;
import in.rishh.junction.management.entity.ApiRoutes;
import in.rishh.junction.management.entity.RouteHeaderRule;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Getter
@AllArgsConstructor
public class RouteResponse {
    private Long id;
    private Long organizationId;
    private String routeId;
    private String name;
    private String pathPattern;
    private String targetBaseUrl;
    private String targetPathPrefix;
    private Integer requestsPerMinute;
    private Integer responseTimeoutMs;
    private boolean idempotencyEnabled;
    private boolean active;
    private Long configurationVersion;
    private Set<String> allowedMethods;
    private List<HeaderRuleResponse> headerRules;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static RouteResponse from(ApiRoutes route){
        List<HeaderRuleResponse> rules = new ArrayList<HeaderRuleResponse>();
        for (RouteHeaderRule r: route.getHeaderRules()){
            rules.add(HeaderRuleResponse.from(r));
        }

        return new RouteResponse(
                route.getId(),
                route.getOrganization().getId(),
                route.getRouteId(),
                route.getName(),
                route.getPathPattern(),
                route.getTargetBaseUrl(),
                route.getTargetPathPrefix(),
                route.getRequestsPerMinute(),
                route.getResponseTimeoutMs(),
                route.isIdempotencyEnabled(),
                route.isActive(),
                route.getConfigurationVersion(),
                route.getAllowedMethods(),
                rules,
                route.getCreatedAt(), route.getUpdatedAt()
        );
    }
}
