package in.rishh.junction.management.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "route_header_rules")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RouteHeaderRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_pk", nullable = false)
    private ApiRoutes route;

    private String direction; // request or a response header rule
    private String action; // The operation to perform on the header, such as add, set (overwrite), append, or remove/delete
    private String headerName; // The exact name of the HTTP header being modified (e.g., X-Forwarded-For, Authorization, Cache-Control).
    private String headerValue; // The value assigned to that header when adding, setting, or appending (usually NULL or ignored if the action is remove).
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
