package dev.serviceops.controller;

import dev.serviceops.dto.ServiceDtos.HeartbeatRequest;
import dev.serviceops.service.ServiceManager;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/v1/heartbeats")
public class HeartbeatController {
    private final ServiceManager manager;
    public HeartbeatController(ServiceManager manager){this.manager=manager;}
    @PostMapping("/{serviceId}")
    public ResponseEntity<Void> heartbeat(@PathVariable Long serviceId,
                                          @RequestHeader("X-Service-API-Key") String apiKey,
                                          @Valid @RequestBody HeartbeatRequest request){
        manager.heartbeat(serviceId,apiKey,request); return ResponseEntity.accepted().build();
    }
}
