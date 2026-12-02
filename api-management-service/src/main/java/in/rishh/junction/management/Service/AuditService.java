package in.rishh.junction.management.Service;

import in.rishh.junction.management.Repository.AuditRecordRepository;
import in.rishh.junction.management.entity.ControlPlaneAuditRecord;
import in.rishh.junction.management.entity.Organization;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditService {
    private final AuditRecordRepository auditRepository;

    public void createAuditRecord(Organization organization,String action,
                    String resourceType, String resourceId,long startedAt, String details){

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication(); // fetching out current authentication object(could be null too)

        String actor = authentication==null? "system" : authentication.getName();

        ControlPlaneAuditRecord auditRecord = new ControlPlaneAuditRecord();

        auditRecord.setOrganization(organization);
        auditRecord.setActor(actor);
        auditRecord.setAction(action);
        auditRecord.setCorrelationId(getCorrelationId()); //TODO
        auditRecord.setResourceType(resourceType);
        auditRecord.setResourceId(resourceId);
        auditRecord.setDurationMs((System.nanoTime() - startedAt)/1000000);
        auditRecord.setDetails(details);
        auditRecord.setResult("SUCCESS");
        auditRecord.setCreatedAt(LocalDateTime.now());

        auditRepository.save(auditRecord);
    }

    private String getCorrelationId(){
        if(!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes)){
            return null;
        }

        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes())
                .getRequest();

        return request.getHeader("X-Correlation-Id"); // assuming the header comes attached to the request.
    }
}
