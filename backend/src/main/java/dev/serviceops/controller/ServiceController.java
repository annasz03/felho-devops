package dev.serviceops.controller;

import dev.serviceops.dto.ServiceDtos.*;
import dev.serviceops.entity.User;
import dev.serviceops.service.AuthService;
import dev.serviceops.service.ServiceManager;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController @RequestMapping("/api/v1/services")
public class ServiceController {
    private final AuthService auth; private final ServiceManager manager;
    public ServiceController(AuthService auth,ServiceManager manager){this.auth=auth;this.manager=manager;}
    private User user(Authentication authentication){return auth.currentUser((String)authentication.getPrincipal());}
    @GetMapping public List<ServiceResponse> list(Authentication authentication){return manager.list(user(authentication));}
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public ServiceResponse create(Authentication authentication,@Valid @RequestBody CreateRequest request){return manager.create(user(authentication),request);}
    @GetMapping("/{id}") public ServiceResponse get(Authentication authentication,@PathVariable Long id){return manager.get(user(authentication),id);}
    @PutMapping("/{id}") public ServiceResponse update(Authentication authentication,@PathVariable Long id,@Valid @RequestBody UpdateRequest request){return manager.update(user(authentication),id,request);}
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication authentication,@PathVariable Long id){manager.delete(user(authentication),id);}
}
