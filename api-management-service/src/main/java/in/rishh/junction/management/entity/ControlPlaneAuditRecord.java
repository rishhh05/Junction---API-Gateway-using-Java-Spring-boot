package in.rishh.junction.management.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "control_plane_audit_records")
@Data
public class ControlPlaneAuditRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @NotBlank
    @Size(max = 100)
    private String actor;

    @NotBlank
    @Size(max = 100)
    private String action;

    @NotBlank
    @Size(max = 100)
    private String resourceType;

    @NotBlank
    @Size(max = 100)
    private String resourceId;

    @Size(max = 100)
    private String correlationId;

    private Long durationMs;

    @NotBlank
    @Size(max = 20)
    private String result;

    @Size(max = 2000)
    private String details;

    @NotNull
    private LocalDateTime createdAt;
}
