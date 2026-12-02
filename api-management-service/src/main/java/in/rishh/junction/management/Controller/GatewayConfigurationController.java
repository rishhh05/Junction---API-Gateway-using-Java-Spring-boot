package in.rishh.junction.management.Controller;

import in.rishh.junction.management.Service.RouteService;
import in.rishh.junction.management.dto.responseDto.RouteResponse;
import in.rishh.junction.management.dto.responseDto.RouteVersionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/gateway/routes")
@RequiredArgsConstructor
public class GatewayConfigurationController {
    private final RouteService routeService;

    @GetMapping
    public ResponseEntity<List<RouteResponse>> getActiveRoutes(){
        return ResponseEntity.ok(routeService.findAllActiveForGateway());
    }
}
