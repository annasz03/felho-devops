package dev.serviceops.service;

import dev.serviceops.dto.AuthDtos.*;
import dev.serviceops.entity.User;
import dev.serviceops.model.Role;
import dev.serviceops.repository.UserRepository;
import dev.serviceops.security.JwtService;
import dev.serviceops.exception.Exceptions.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users; private final PasswordEncoder encoder; private final JwtService jwt;
    public AuthService(UserRepository users,PasswordEncoder encoder,JwtService jwt){this.users=users;this.encoder=encoder;this.jwt=jwt;}
    @Transactional
    public AuthResponse register(RegisterRequest r){
        if(users.existsByEmail(r.email().toLowerCase())) throw new ApiException(HttpStatus.CONFLICT,"Email already registered");
        User u=new User(); u.setEmail(r.email().toLowerCase()); u.setPasswordHash(encoder.encode(r.password()));
        u.setDisplayName(r.displayName()); u.setRole(Role.USER); users.save(u);
        return new AuthResponse(jwt.generate(u.getEmail(),u.getRole().name()),u.getEmail(),u.getRole().name());
    }
    public AuthResponse login(LoginRequest r){
        User u=users.findByEmail(r.email().toLowerCase()).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"Invalid credentials"));
        if(!encoder.matches(r.password(),u.getPasswordHash())) throw new ApiException(HttpStatus.UNAUTHORIZED,"Invalid credentials");
        return new AuthResponse(jwt.generate(u.getEmail(),u.getRole().name()),u.getEmail(),u.getRole().name());
    }
    public User currentUser(String email){return users.findByEmail(email).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"Unauthorized")); }
}
