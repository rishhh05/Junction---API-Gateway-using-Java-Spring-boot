package in.rishh.junction.management.Controller;

import in.rishh.junction.management.Service.HealthService;
import in.rishh.junction.management.dto.responseDto.HealthResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/health")
public class HealthController {
    private final HealthService healthService;
    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    @GetMapping
    public ResponseEntity<HealthResponseDto> Health(){
        String dbStatus = healthService.getHealth();
        return ResponseEntity.ok(new HealthResponseDto("UP",dbStatus, LocalDateTime.now()));
    }
}
