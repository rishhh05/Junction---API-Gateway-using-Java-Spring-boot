package in.rishh.junction.management.Service;

import in.rishh.junction.management.Repository.OrganizationRepository;
import in.rishh.junction.management.entity.Organization;
import in.rishh.junction.management.entity.OrganizationStatus;
import in.rishh.junction.management.exception.ApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component // spring will create a bean of it at the runtime
@RequiredArgsConstructor
public class TenantContext {

    private final OrganizationRepository organizationRepository;

    public Organization getOrganization(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication(); // fetch the authentication object of the current user

        if(!(authentication instanceof JwtAuthenticationToken)){ // authentication object must be a JwtAuthenticationToken in our case
            throw new ApiException(HttpStatus.FORBIDDEN,"Tenant Authenticated identity is Missing");
        }

        Long organizationId = ((JwtAuthenticationToken) authentication).getToken().getClaim("organisationId");

        if(organizationId == null){
            throw new ApiException(HttpStatus.FORBIDDEN, "Tenant Authenticated identity is missing");
        }

        Organization organization = organizationRepository.findById(organizationId)
                .orElseThrow(()-> new ApiException(HttpStatus.FORBIDDEN,"Organization does not exists"));

        if(organization.getStatus() != OrganizationStatus.ACTIVE){
            throw new ApiException(HttpStatus.FORBIDDEN,"Organization is currently in-active");
        }

        return organization;
    }
}
