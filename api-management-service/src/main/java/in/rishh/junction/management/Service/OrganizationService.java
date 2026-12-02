package in.rishh.junction.management.Service;

import in.rishh.junction.management.Repository.AuditRecordRepository;
import in.rishh.junction.management.Repository.ManagementUserRepository;
import in.rishh.junction.management.Repository.OrganizationRepository;
import in.rishh.junction.management.Repository.RoleRepository;
import in.rishh.junction.management.dto.requestDto.OrganizationRequest;
import in.rishh.junction.management.dto.requestDto.OrganizationStatusRequest;
import in.rishh.junction.management.dto.requestDto.TenantAdminRequest;
import in.rishh.junction.management.dto.requestDto.TenantOrganizationRequest;
import in.rishh.junction.management.dto.responseDto.OrganizationResponse;
import in.rishh.junction.management.dto.responseDto.TenantAdminResponse;
import in.rishh.junction.management.entity.ManagementUser;
import in.rishh.junction.management.entity.Organization;
import in.rishh.junction.management.entity.OrganizationStatus;
import in.rishh.junction.management.entity.Role;
import in.rishh.junction.management.exception.ApiException;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrganizationService{
    private final OrganizationRepository organizationRepository;
    private final ManagementUserRepository managementUserRepository;
    private final RoleRepository roleRepository;
    private final AuditService auditService;
    private final BCryptPasswordEncoder passwordEncoder;
    private final TenantContext tenantContext;

    public OrganizationResponse createOrganization(OrganizationRequest organizationRequest) {
        long startedAt = System.nanoTime();
        if(organizationRepository.existsByNameIgnoreCase(organizationRequest.getName())){
            throw new ApiException(HttpStatus.CONFLICT,"Organization with this name already exists");
        }
        if(organizationRepository.existsBySlugIgnoreCase(organizationRequest.getSlug())){
            throw new ApiException(HttpStatus.CONFLICT,"Organization with this slug already exists");
        }

        // create organization
        Organization organization = Organization.builder()
                .name(organizationRequest.getName())
                .slug(organizationRequest.getSlug())
                .status(OrganizationStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        organizationRepository.save(organization);

        auditService.createAuditRecord(organization, "CREATE_ORGANIZATION", "ORGANIZATION",
                organization.getId().toString(), startedAt,
                "Organization created in PENDING status");
        return OrganizationResponse.from(organization);
    }

    @Transactional(readOnly = true)
    public OrganizationResponse findOrganization(Long orgId) {
        Organization organization = organizationRepository.findByIdAndStatusNot(orgId, OrganizationStatus.DELETED)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Organization not found"));

        return OrganizationResponse.from(organization);
    }

    @Transactional(readOnly = true)
    public List<OrganizationResponse> findAll() {
        List<OrganizationResponse> response = new ArrayList<>(); // ArrayList which will store OrganizationResponse

        for(Organization organization : organizationRepository.findAllByStatusNot(OrganizationStatus.DELETED)) {
            response.add(OrganizationResponse.from(organization));
        }

        return response;
    }

    @Transactional
    public OrganizationResponse updateOrganization(Long orgId, OrganizationRequest organizationRequest) {
        long startedAt = System.nanoTime();

        Organization organization = organizationRepository.findByIdAndStatusNot(orgId,OrganizationStatus.DELETED)
                .orElseThrow(()-> new ApiException(HttpStatus.NOT_FOUND,"Organization not found"));

        //find does this name and slug exists accept for current organization?? if not then allow to save
        if(organizationRepository.existsByNameIgnoreCaseAndIdNot(organizationRequest.getName(),orgId)) {
            throw new ApiException(HttpStatus.CONFLICT,"Organization name already exists");
        }
        if(organizationRepository.existsBySlugIgnoreCaseAndIdNot(organizationRequest.getSlug(),orgId)){
            throw new ApiException(HttpStatus.CONFLICT,"Organization slug already exists");
        }

        organization.setName(organizationRequest.getName());
        organization.setSlug(organizationRequest.getSlug());
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.createAuditRecord(organization, "UPDATE_ORGANIZATION",
                "ORGANIZATION", orgId.toString(), startedAt,
                "Organization name and slug updated");

        return OrganizationResponse.from(organization);
    }

    @Transactional
    public OrganizationResponse updateOrganizationStatus(Long orgId, OrganizationStatusRequest organizationStatusRequest) {
        long startedAt = System.nanoTime();

        Organization organization = organizationRepository.findByIdAndStatusNot(orgId,OrganizationStatus.DELETED)
                .orElseThrow(()-> new ApiException(HttpStatus.NOT_FOUND,"Organization not found"));

        if(organizationStatusRequest.getStatus() == OrganizationStatus.DELETED) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Use DELETE to soft-delete an organization");
        }

        organization.setStatus(organizationStatusRequest.getStatus());
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.createAuditRecord(organization, "CHANGE_ORGANIZATION_STATUS",
                "ORGANIZATION", orgId.toString(),
                startedAt, "Status changed to " + organizationStatusRequest.getStatus());
        return OrganizationResponse.from(organization);
    }

    @Transactional
    public void deleteOrganization(Long orgId) {
        //soft delete a organization

        long startedAt = System.nanoTime();
        Organization organization = organizationRepository.findByIdAndStatusNot(orgId,OrganizationStatus.DELETED)
                .orElseThrow(()-> new ApiException(HttpStatus.NOT_FOUND,"Organization not found"));

        organization.setStatus(OrganizationStatus.DELETED);
        organization.setDeletedAt(LocalDateTime.now());
        organization.setUpdatedAt(LocalDateTime.now());

        auditService.createAuditRecord(organization, "DELETE_ORGANIZATION",
                "ORGANIZATION", orgId.toString(), startedAt,
                "Organization soft-deleted");
    }

    // endpoints to manage Tenant-Admin of an Organization
    @Transactional
    public TenantAdminResponse createTenantAdmin(Long orgId, TenantAdminRequest tenantAdminRequest) {
        long startedAt = System.nanoTime();

        // if organization id or username currently exists then disallow creation. (our design decision to keep 1 admin for 1 organization)
        if(managementUserRepository.findByOrganizationId(orgId).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Management User with the organizationId exists");
        }
        if(managementUserRepository.existsByUsername(tenantAdminRequest.getUsername())){
            throw new ApiException(HttpStatus.CONFLICT,"Management User with username exists");
        }

        // create tenant admin
        Organization organization = organizationRepository.findByIdAndStatusNot(orgId,OrganizationStatus.DELETED)
               .orElseThrow(()-> new ApiException(HttpStatus.NOT_FOUND,"Organization with this organizationId does not exists"));

        Role role = roleRepository.findByName("TENANT_ADMIN")
                        .orElseThrow(()-> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR,"Required role not found"));
        ManagementUser managementUser = ManagementUser.builder()
                .username(tenantAdminRequest.getUsername())
                .password(passwordEncoder.encode(tenantAdminRequest.getPassword()))
                .organization(organization)
                .role(role)
                .enabled(tenantAdminRequest.isEnabled())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        managementUserRepository.save(managementUser);

        auditService.createAuditRecord(organization, "CREATE_TENANT_ADMIN",
                "MANAGEMENT_USER", managementUser.getId().toString(),
                startedAt, "Tenant administrator created");
        return TenantAdminResponse.from(managementUser);
    }

    @Transactional(readOnly = true)
    public TenantAdminResponse getTenantAdmin(Long orgId) {
        ManagementUser managementUser = managementUserRepository.findByOrganizationId(orgId)
                .orElseThrow( ()-> new ApiException(HttpStatus.NOT_FOUND,"Management user with current organizationId is not found"));
        return TenantAdminResponse.from(managementUser);
    }

    @Transactional
    public TenantAdminResponse updateTenantAdmin(Long orgId, TenantAdminRequest tenantAdminRequest) {
        // if user is itself not present
        ManagementUser managementUser = managementUserRepository.findByOrganizationId(orgId)
                .orElseThrow( ()-> new ApiException(HttpStatus.NOT_FOUND,"Management user with current organizationId is not found"));

        // if username is conflicting with other organization management user
        if(managementUserRepository.existsByUsernameAndIdNot(tenantAdminRequest.getUsername(),managementUser.getId())){
            throw new ApiException(HttpStatus.CONFLICT,"Username already exists");
        }
        // modify user attributes
        managementUser.setUsername(tenantAdminRequest.getUsername());
        managementUser.setPassword(passwordEncoder.encode(tenantAdminRequest.getPassword()));
        managementUser.setEnabled(tenantAdminRequest.isEnabled());
        managementUser.setUpdatedAt(LocalDateTime.now());

        return TenantAdminResponse.from(managementUser);
    }

    @Transactional
    public void deleteTenantAdmin(Long orgId) {
        ManagementUser managementUser = managementUserRepository.findByOrganizationId(orgId)
                .orElseThrow( ()-> new ApiException(HttpStatus.NOT_FOUND,"Management user with current organizationId is not found"));

        managementUserRepository.delete(managementUser);
    }

    // Methods for Tenant-Admin Endpoints
    @Transactional(readOnly = true)
    public OrganizationResponse getOwnOrganization() {
        // fetched organization from the Jwt Token.
        return OrganizationResponse.from(tenantContext.getOrganization());
    }

    @Transactional
    public OrganizationResponse updateOwnOrganization(TenantOrganizationRequest request) {


        Organization organization = tenantContext.getOrganization();

        if(!organization.getName().equalsIgnoreCase(request.getName())
                && organizationRepository.existsByNameIgnoreCase(request.getName())
        ) {
            throw new ApiException(HttpStatus.CONFLICT, "Organization name already exists");
        }

        organization.setName(request.getName());
        organization.setUpdatedAt(LocalDateTime.now());

        return OrganizationResponse.from(organization);
    }

}
