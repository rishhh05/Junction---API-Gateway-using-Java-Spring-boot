package in.rishh.junction.management.Service;

import in.rishh.junction.management.Repository.ManagementUserRepository;
import in.rishh.junction.management.dto.requestDto.AuthenticationRequest;
import in.rishh.junction.management.dto.responseDto.AuthenticationResponse;
import in.rishh.junction.management.entity.ManagementUser;
import in.rishh.junction.management.entity.OrganizationStatus;
import in.rishh.junction.management.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class AuthenticationService {
    private final ManagementUserRepository managementUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;
    private final long jwtExpirationSeconds;

    public AuthenticationService(ManagementUserRepository managementUserRepository,
                                 PasswordEncoder passwordEncoder,
                                 JwtEncoder jwtEncoder,
                                 @Value("${jwt.expiration-seconds}")long jwtExpirationSeconds) {
        this.managementUserRepository = managementUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
        this.jwtExpirationSeconds = jwtExpirationSeconds;
    }

    @Transactional(readOnly = true)
    public AuthenticationResponse login(AuthenticationRequest authenticationRequest){
        // match login credentials and generate a jwt token.
        ManagementUser mg_user = managementUserRepository.findByUsername(authenticationRequest.getUsername())
                .orElseThrow(()-> invalidCredentials());

        if(!mg_user.getEnabled() || !passwordEncoder.matches(authenticationRequest.getPassword(), mg_user.getPassword())){
            throw invalidCredentials();
        }
        if(mg_user.getOrganization()!=null && mg_user.getOrganization().getStatus() != OrganizationStatus.ACTIVE){
            throw new ApiException(HttpStatus.FORBIDDEN,"Organisation is not active currently");
        }
        // till this point user credentials matches, now we need to generate a jwt token

        Instant issuedAt = Instant.now();
        String role = mg_user.getRole().getName();
        Long organisationId = mg_user.getOrganization() == null ? null : mg_user.getOrganization().getId();

        JwtClaimsSet.Builder claimsSet = JwtClaimsSet.builder()
                .issuer("junction-api-management")
                .issuedAt(issuedAt)
                .expiresAt(issuedAt.plusSeconds(jwtExpirationSeconds))
                .subject(mg_user.getUsername())
                .claim("role", role);

            if(organisationId != null){
                claimsSet.claim("organisationId",organisationId);
            }
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claimsSet.build())).getTokenValue();

        return new AuthenticationResponse(token,"Bearer",jwtExpirationSeconds,role,organisationId);
    }

    public RuntimeException invalidCredentials(){
        return new ApiException(HttpStatus.UNAUTHORIZED,"Invalid username or password");
    }
}
