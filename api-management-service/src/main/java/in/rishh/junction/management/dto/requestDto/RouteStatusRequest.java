package in.rishh.junction.management.dto.requestDto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RouteStatusRequest {
    @NotNull
    private Boolean active;
}
