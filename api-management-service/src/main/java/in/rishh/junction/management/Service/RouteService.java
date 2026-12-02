package in.rishh.junction.management.Service;

import in.rishh.junction.management.Repository.ApiRouteRepository;
import in.rishh.junction.management.Repository.AuditRecordRepository;
import in.rishh.junction.management.Repository.RouteConfigurationVersionsRepository;
import in.rishh.junction.management.dto.responseDto.AuditRecordResponse;
import in.rishh.junction.management.dto.responseDto.RouteVersionResponse;
import in.rishh.junction.management.dto.requestDto.HeaderRuleRequest;
import in.rishh.junction.management.dto.requestDto.RouteRequest;
import in.rishh.junction.management.dto.requestDto.RouteStatusRequest;
import in.rishh.junction.management.dto.responseDto.RouteResponse;
import in.rishh.junction.management.entity.*;
import in.rishh.junction.management.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class RouteService {

    private final ApiRouteRepository apiRouteRepository;
    private final RouteConfigurationVersionsRepository versionRepository;
    private final AuditRecordRepository auditRepository;
    private final AuditService auditService;
    private final TenantContext tenantContext;
    private final ObjectMapper objectMapper;


    @Transactional
    public RouteResponse create(RouteRequest routeRequest) {
        long startedAt = System.nanoTime();
        Organization organization = tenantContext.getOrganization(); // will use organizationId from the jwt to fetch the organization.

        validate(routeRequest, organization);

        if(apiRouteRepository.existsByOrganizationIdAndRouteId(organization.getId(), routeRequest.getRouteId())) {
            throw new ApiException(HttpStatus.CONFLICT, "Route ID already exists for this organization");
        }

        ApiRoutes route = new ApiRoutes();

        route.setOrganization(organization);
        route.setConfigurationVersion(1L);
        route.setCreatedAt(LocalDateTime.now()); // rest all fields will remain same as in the validated request and using apply() function those fields will be set (pass by reference).

        apply(route, routeRequest);
        apiRouteRepository.save(route);
        saveVersion(route, "CREATED");

        auditService.createAuditRecord(organization, "CREATE_ROUTE",
                "API_ROUTE", route.getRouteId(), startedAt,
                "Route configuration version 1 created");

        return RouteResponse.from(route);
    }

    @Transactional(readOnly = true)
    public List<RouteResponse> findAllForTenant() {
        Organization organization = tenantContext.getOrganization();
        List<ApiRoutes> tenantRoutesList = apiRouteRepository.findAllByOrganizationId(organization.getId());

        List<RouteResponse> routeResponseList = new ArrayList<>();
        for(ApiRoutes routes : tenantRoutesList){
            routeResponseList.add(RouteResponse.from(routes));
        }

        return routeResponseList;
    }

    @Transactional(readOnly = true)
    public RouteResponse findById(Long rId) {
        Organization organization = tenantContext.getOrganization();

        ApiRoutes apiRoute = apiRouteRepository.findByIdAndOrganizationId(rId, organization.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,"Route doesn't exist"));
        return RouteResponse.from(apiRoute);
    }

    @Transactional
    public RouteResponse update(Long rId, RouteRequest routeRequest) {
        long startedAt = System.nanoTime();
        Organization organization = tenantContext.getOrganization();
        ApiRoutes apiRoute = apiRouteRepository.findByIdAndOrganizationId(rId, organization.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,"Route doesn't exist"));

        if(!apiRoute.getRouteId().equals(routeRequest.getRouteId())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "routeId cannot be changed");
        }

        validate(routeRequest,organization);

        apiRoute.setConfigurationVersion(apiRoute.getConfigurationVersion() + 1);

        apply(apiRoute, routeRequest);

        saveVersion(apiRoute, "UPDATED");

        auditService.createAuditRecord(organization, "UPDATE_ROUTE", "API_ROUTE",
                apiRoute.getRouteId(), startedAt, "Route configuration version " +
                        apiRoute.getConfigurationVersion() + " created");

        return RouteResponse.from(apiRoute);
    }

    @Transactional
    public RouteResponse changeStatus(Long rId, RouteStatusRequest routeStatusRequest) {
        long startedAt = System.nanoTime();
        Organization organization = tenantContext.getOrganization();

        ApiRoutes apiRoute = apiRouteRepository.findByIdAndOrganizationId(rId, organization.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,"Route doesn't exist"));

        apiRoute.setActive(routeStatusRequest.getActive());
        apiRoute.setConfigurationVersion(apiRoute.getConfigurationVersion() + 1);
        apiRoute.setUpdatedAt(LocalDateTime.now());

        String changeType = routeStatusRequest.getActive() ? "ACTIVATED" : "DEACTIVATED";
        String action = routeStatusRequest.getActive() ? "ACTIVATE_ROUTE" : "DEACTIVATE_ROUTE";
        saveVersion(apiRoute, changeType);

        auditService.createAuditRecord(organization, action, "API_ROUTE", apiRoute.getRouteId(), startedAt,
                "Route configuration version " + apiRoute.getConfigurationVersion() + " created");

        return RouteResponse.from(apiRoute);
    }

    @Transactional
    public void delete(Long rId) {
        long startedAt = System.nanoTime();
        Organization organization = tenantContext.getOrganization();

        ApiRoutes apiRoute = apiRouteRepository.findByIdAndOrganizationId(rId, organization.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,"Route doesn't exist"));
        apiRoute.setConfigurationVersion(apiRoute.getConfigurationVersion() + 1);
        apiRoute.setUpdatedAt(LocalDateTime.now());

        saveVersion(apiRoute, "DELETED");

        auditService.createAuditRecord(organization, "DELETE_ROUTE", "API_ROUTE", apiRoute.getRouteId(), startedAt,
                "Final configuration saved as version " + apiRoute.getConfigurationVersion());

        apiRouteRepository.delete(apiRoute);
    }

    @Transactional(readOnly = true)
    public List<RouteVersionResponse> getVersions(String routeId) {
        Organization organization = tenantContext.getOrganization();

        List<RouteConfigurationVersions> versions = versionRepository
                .findAllByOrganizationIdAndRouteIdOrderByVersionNumberDesc(organization.getId(), routeId);

        List<RouteVersionResponse> response = new ArrayList<RouteVersionResponse>();

        for(RouteConfigurationVersions version : versions) {
            response.add(RouteVersionResponse.from(version));
        }
        return response;
    }
    //GATEWAY methods
    @Transactional(readOnly = true)
    public List<RouteResponse> findAllActiveForGateway(){
        List<ApiRoutes> routes = apiRouteRepository.findAllByActiveTrueAndOrganizationStatus(OrganizationStatus.ACTIVE);
        List<RouteResponse> result = new ArrayList<RouteResponse>();
        for(ApiRoutes apiRoutes : routes){
            result.add(RouteResponse.from(apiRoutes));
        }

        return result;
    }

    private void validate(RouteRequest request, Organization organization) {
        String tenantPrefix = "/" + organization.getSlug() + "/";
    // Checks for validating fields.
        // path pattern must start with /orgSlug/
        if(!request.getPathPattern().startsWith(tenantPrefix)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "pathPattern must start with the tenant prefix " + tenantPrefix);
        }

        // path prefix must start with a /
        if(!request.getTargetPathPrefix().startsWith("/")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "targetPathPrefix must start with /");
        }

        // targetBaseUrl must be an http or https url.
        try {
            URI uri = URI.create(request.getTargetBaseUrl());
            if(!"http".equalsIgnoreCase(uri.getScheme()) && !"https".equalsIgnoreCase(uri.getScheme())) {
                throw new IllegalArgumentException();
            }
        }
        catch(IllegalArgumentException exception) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "targetBaseUrl must be a valid HTTP or HTTPS URL");
        }

        normalizeMethods(request.getRouteAllowedMethods());

        for(HeaderRuleRequest rule : request.getHeaderRules()) {
            String direction = rule.getDirection().toUpperCase(Locale.ENGLISH); // REQUEST, RESPONSE
            String action = rule.getAction().toUpperCase(Locale.ENGLISH); // ADD, REMOVE only
            if(!"REQUEST".equals(direction) && !"RESPONSE".equals(direction)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Header direction must be REQUEST or RESPONSE");
            }
            if(!"ADD".equals(action) && !"REMOVE".equals(action)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Header action must be ADD or REMOVE");
            }
            if("ADD".equals(action) && (rule.getHeaderValue() == null || rule.getHeaderValue().trim().isEmpty())) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "ADD header rules require headerValue");
            }
        }
    }

    private Set<String> normalizeMethods(Set<String> methods) {
        // ensuring and transforming into a new Set<String>.
        Set<String> normalized = new HashSet<String>();
        for(String method : methods) {
            String value = method.toUpperCase(Locale.ENGLISH);
            try {
                HttpMethod.valueOf(value); // must be a GET, POST,PATCH or a valid http method.
            }
            catch(IllegalArgumentException exception) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Unsupported HTTP method: " + method);
            }
            normalized.add(value);
        }
        return normalized;
    }

    private void saveVersion(ApiRoutes route, String changeType) {
        RouteConfigurationVersions version = new RouteConfigurationVersions();

        version.setOrganization(route.getOrganization());
        version.setRouteId(route.getRouteId());
        version.setVersionNumber(route.getConfigurationVersion());
        version.setChangeType(changeType);
        version.setConfigurationSnapshot(
                objectMapper.writeValueAsString(RouteResponse.from(route))
        );
        version.setCreatedAt(LocalDateTime.now());
        versionRepository.save(version);
    }


    private void apply(ApiRoutes route, RouteRequest request) {
        route.setRouteId(request.getRouteId());
        route.setName(request.getRouteName());
        route.setPathPattern(request.getPathPattern());
        route.setTargetBaseUrl(request.getTargetBaseUrl());
        route.setTargetPathPrefix(request.getTargetPathPrefix());
        route.setRequestsPerMinute(request.getRequestPerMinute());
        route.setResponseTimeoutMs(request.getRequestTimeoutMs());
        route.setIdempotencyEnabled(request.isIdempotencyEnabled());
        route.setActive(request.isActive());
        route.setUpdatedAt(LocalDateTime.now());
        route.setAllowedMethods(
                normalizeMethods(request.getRouteAllowedMethods())
        );

        route.getHeaderRules().clear();
        for(HeaderRuleRequest ruleRequest : request.getHeaderRules()) {
            RouteHeaderRule rule = new RouteHeaderRule();
            rule.setRoute(route);
            rule.setDirection(ruleRequest.getDirection().toUpperCase(Locale.ENGLISH));
            rule.setAction(ruleRequest.getAction().toUpperCase(Locale.ENGLISH));
            rule.setHeaderName(ruleRequest.getHeaderName());
            rule.setHeaderValue(ruleRequest.getHeaderValue());
            rule.setCreatedAt(LocalDateTime.now());
            rule.setUpdatedAt(LocalDateTime.now());
            route.getHeaderRules().add(rule);
        }
    }

    @Transactional(readOnly = true)
    public List<AuditRecordResponse> getAuditRecords() {
        Organization organization = tenantContext.getOrganization();

        List<ControlPlaneAuditRecord> auditRecordsList = auditRepository.findAllByOrganizationIdOrderByCreatedAtDesc(organization.getId());
        List<AuditRecordResponse> response = new ArrayList<>();

        for(ControlPlaneAuditRecord auditRecord: auditRecordsList){
            response.add(AuditRecordResponse.from(auditRecord));
        }

        return response;
    }
}
