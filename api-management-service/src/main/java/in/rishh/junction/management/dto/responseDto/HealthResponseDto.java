package in.rishh.junction.management.dto.responseDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class HealthResponseDto {

    public String serviceStatus;
    public String dbStatus;
    public LocalDateTime timestamp;
}
