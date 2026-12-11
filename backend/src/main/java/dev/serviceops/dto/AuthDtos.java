package dev.serviceops.dto;
import jakarta.validation.constraints.*;
public class AuthDtos {
    public record RegisterRequest(@NotBlank @Size(max=120) String displayName,
                                  @Email @NotBlank String email,
                                  @NotBlank @Size(min=8,max=72) String password) {}
    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}
    public record AuthResponse(String token, String email, String role) {}
}
