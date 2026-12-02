package in.rishh.junction.management.dto.requestDto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Data
public class RouteRequest {

    @NotBlank
    @Size(max = 100)
    private String routeId;
    @NotBlank // disallows null, "", " ", whereas @NotEmpty disallows null, "" only
    @Size(max = 200)
    private String routeName;

    @NotBlank
    @Size(max = 500)
    private String pathPattern;

    @NotBlank
    @Size(max = 1000)
    private String targetBaseUrl;

    @NotBlank
    @Size(max = 500)
    private String targetPathPrefix;

    @Min(1)
    private Integer requestPerMinute;

    @NotNull
    @Min(1)
    private Integer requestTimeoutMs;

    private boolean idempotencyEnabled;
    private boolean active;

    private Set<@NotBlank String> routeAllowedMethods = new HashSet<String>();
    private List<@Valid HeaderRuleRequest> headerRules = new ArrayList<HeaderRuleRequest>();
}
