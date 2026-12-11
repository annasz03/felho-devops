package dev.serviceops.controller;

import dev.serviceops.dto.IncidentDtos.*;
import dev.serviceops.entity.User;
import dev.serviceops.model.IncidentStatus;
import dev.serviceops.service.AuthService;
import dev.serviceops.service.IncidentService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/v1/incidents")
public class IncidentController {
    private final IncidentService incidents; private final AuthService auth;
    public IncidentController(IncidentService incidents,AuthService auth){this.incidents=incidents;this.auth=auth;}
    private User currentUser(Authentication authentication){return auth.currentUser((String)authentication.getPrincipal());}
    @GetMapping public List<IncidentResponse> list(Authentication authentication){return incidents.list(currentUser(authentication));}
    @GetMapping("/{id}") public IncidentResponse get(Authentication authentication,@PathVariable Long id){return incidents.get(currentUser(authentication),id);}
    @PatchMapping("/{id}/status") public IncidentResponse status(Authentication authentication,@PathVariable Long id,@RequestParam IncidentStatus status){return incidents.transition(currentUser(authentication),id,status);}
    @PostMapping("/{id}/comments") public void comment(Authentication authentication,@PathVariable Long id,@Valid @RequestBody CommentRequest request){
        incidents.comment(id,currentUser(authentication),request.body());
    }
    @GetMapping("/{id}/comments") public List<CommentResponse> comments(Authentication authentication,@PathVariable Long id){return incidents.comments(currentUser(authentication),id);}
}
