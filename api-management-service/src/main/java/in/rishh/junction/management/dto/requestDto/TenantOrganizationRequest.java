package in.rishh.junction.management.dto.requestDto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TenantOrganizationRequest {

    @NotBlank
    @Size(max = 150)
    private String name;

}
