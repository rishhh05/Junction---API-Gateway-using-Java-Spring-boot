package in.rishh.junction.management.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HealthResponseDto {

    public String appName;
    public String appDescription;
    public String appStatus;
}
