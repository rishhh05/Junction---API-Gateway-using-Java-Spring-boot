package in.rishh.junction.management.Controller;

import in.rishh.junction.management.Service.RouteService;
import in.rishh.junction.management.dto.requestDto.RouteRequest;
import in.rishh.junction.management.dto.requestDto.RouteStatusRequest;
import in.rishh.junction.management.dto.responseDto.AuditRecordResponse;
import in.rishh.junction.management.dto.responseDto.RouteResponse;
import in.rishh.junction.management.dto.responseDto.RouteVersionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tenant")
@RequiredArgsConstructor
public class TenantRouteController {

    private final RouteService routeService;

    //create
    @PostMapping("/routes")
    public ResponseEntity<RouteResponse> createRoute(@Valid @RequestBody RouteRequest routeRequest){
        return ResponseEntity.status(HttpStatus.CREATED).body(routeService.create(routeRequest));
    }

    //find all routes
    @GetMapping("/routes")
    public ResponseEntity<List<RouteResponse>> findAll() {
        return ResponseEntity.ok(routeService.findAllForTenant());
    }

    //find specific route
    @GetMapping("/routes/{id}")
    public ResponseEntity<RouteResponse> findById(@PathVariable(name = "id") Long rId) {
        return ResponseEntity.ok(routeService.findById(rId));
    }

    // update route
    @PutMapping("/routes/{id}")
    public ResponseEntity<RouteResponse> update(@PathVariable(name = "id") Long rId,
                                                @Valid @RequestBody RouteRequest routeRequest) {
        return ResponseEntity.ok(routeService.update(rId, routeRequest));
    }

    //update status of a specific route
    @PatchMapping("/routes/{id}/status")
    public ResponseEntity<RouteResponse> updateStatus(@PathVariable(name = "id") Long rId,
                                                  @Valid @RequestBody RouteStatusRequest routeStatusRequest) {
        return ResponseEntity.ok(routeService.changeStatus(rId, routeStatusRequest));
    }

    @DeleteMapping("routes/{id}")
    public ResponseEntity<Void> deleteRoute(@PathVariable(name = "id") Long rId){
        routeService.delete(rId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/route-versions/{routeId}")
    public ResponseEntity<List<RouteVersionResponse>> getVersions( @PathVariable(name = "routeId") String routeId) {
        return ResponseEntity.ok(routeService.getVersions(routeId));
    }

    @GetMapping("/audit-records")
    public ResponseEntity<List<AuditRecordResponse>> getAuditRecords() {
        return ResponseEntity.ok(routeService.getAuditRecords());
    }
}
