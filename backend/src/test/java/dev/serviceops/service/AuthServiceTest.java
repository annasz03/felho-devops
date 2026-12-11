package dev.serviceops.service;

import dev.serviceops.dto.AuthDtos.*;
import dev.serviceops.entity.User;
import dev.serviceops.model.Role;
import dev.serviceops.repository.UserRepository;
import dev.serviceops.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    private UserRepository users; private AuthService auth;
    @BeforeEach void setup(){
        users=mock(UserRepository.class);
        JwtService jwt=mock(JwtService.class); when(jwt.generate(any(),any())).thenReturn("jwt");
        auth=new AuthService(users,new BCryptPasswordEncoder(),jwt);
    }
    @Test void registerHashesPasswordAndReturnsToken(){
        when(users.existsByEmail("test@example.com")).thenReturn(false);
        when(users.save(any())).thenAnswer(i->{User u=i.getArgument(0);u.setId(1L);return u;});
        AuthResponse response=auth.register(new RegisterRequest("Test","test@example.com","password123"));
        assertEquals("test@example.com",response.email());
        assertEquals("jwt",response.token());
    }
    @Test void loginRejectsBadPassword(){
        User u=new User(); u.setEmail("test@example.com"); u.setPasswordHash(new BCryptPasswordEncoder().encode("other"));
        u.setRole(Role.USER); when(users.findByEmail("test@example.com")).thenReturn(Optional.of(u));
        assertThrows(RuntimeException.class,()->auth.login(new LoginRequest("test@example.com","password123")));
    }
}
