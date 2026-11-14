package in.rishh.junction.management.Controller;

import in.rishh.junction.management.Service.OrganizationService;
import in.rishh.junction.management.dto.requestDto.OrganizationRequest;
import in.rishh.junction.management.dto.requestDto.OrganizationStatusRequest;
import in.rishh.junction.management.dto.requestDto.TenantAdminRequest;
import in.rishh.junction.management.dto.responseDto.OrganizationResponse;
import in.rishh.junction.management.dto.responseDto.TenantAdminResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/platform/organization")
@RequiredArgsConstructor
public class PlatformOrganizationController {

    private final OrganizationService organizationService;

    // organization endpoints
    @PostMapping
    public ResponseEntity<OrganizationResponse> create(@Valid @RequestBody OrganizationRequest organizationRequest){
        OrganizationResponse organizationResponse = organizationService.createOrganization(organizationRequest);
            return ResponseEntity.ok(organizationResponse);
    }

    @GetMapping("/{id}") // organizationId
    public ResponseEntity<OrganizationResponse> getOne(@PathVariable("id") Long orgId){
        OrganizationResponse organizationResponse = organizationService.findOrganization(orgId);
        return ResponseEntity.ok(organizationResponse);
    }

    @GetMapping
    public ResponseEntity<List<OrganizationResponse>> getAll(){
        List<OrganizationResponse> organizationResponse = organizationService.findAll();
        return ResponseEntity.ok(organizationResponse);
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrganizationResponse> updateOrg(@PathVariable("id") Long orgId,
                                                          @Valid @RequestBody OrganizationRequest organizationRequest){
        OrganizationResponse organizationResponse = organizationService.updateOrganization(orgId,organizationRequest);
        return ResponseEntity.ok(organizationResponse);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrganizationResponse> updateOrgStatus(@PathVariable("id") Long orgId,
                                                                @Valid @RequestBody OrganizationStatusRequest organizationStatusRequest){
        OrganizationResponse organizationResponse = organizationService.updateOrganizationStatus(orgId,organizationStatusRequest);
        return ResponseEntity.ok(organizationResponse);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<OrganizationResponse> deleteOrganization(@PathVariable("id") Long orgId){
        organizationService.deleteOrganization(orgId);
        return ResponseEntity.noContent().build();
    }

    //tenant-admin endpoints
    @PostMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> createTenantAdmin(@PathVariable("organizationId") Long orgId,
                                                                 @Valid @RequestBody TenantAdminRequest tenantAdminRequest){
        TenantAdminResponse tenantResponse = organizationService.createTenantAdmin(orgId,tenantAdminRequest);
        return ResponseEntity.ok(tenantResponse);
    }

    @GetMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> getTenantAdmin(@PathVariable("organizationId") Long orgId){
        TenantAdminResponse tenantResponse = organizationService.getTenantAdmin(orgId);
        return ResponseEntity.ok(tenantResponse);
    }

    @PutMapping("/{organizationId}/tenant-admin")
    public ResponseEntity<TenantAdminResponse> updateTenantAdmin(@PathVariable("organizationId") Long orgId,
                                                                 @Valid @RequestBody TenantAdminRequest tenantAdminRequest){
        TenantAdminResponse tenantResponse = organizationService.updateTenantAdmin(orgId,tenantAdminRequest);
        return ResponseEntity.ok(tenantResponse);
    }

    @DeleteMapping(("/{organizationId}/tenant-admin"))
    public ResponseEntity<TenantAdminResponse> deleteTenantAdmin(@PathVariable("organizationId") Long orgId){
        organizationService.deleteTenantAdmin(orgId);
        return ResponseEntity.noContent().build();
    }
}
