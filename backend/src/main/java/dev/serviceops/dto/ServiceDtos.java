package dev.serviceops.dto;
import jakarta.validation.constraints.*;
import java.time.Instant;
public class ServiceDtos {
    public record CreateRequest(@NotBlank @Size(max=120) String name,
                                @Size(max=1000) String description,
                                @NotBlank String endpointUrl,
                                @Min(1000) @Max(86400000) long monitoringIntervalMs,
                                @Min(1) @Max(10) int failureThreshold) {}
    public record UpdateRequest(@NotBlank @Size(max=120) String name,
                                @Size(max=1000) String description,
                                @NotBlank String endpointUrl,
                                @Min(1000) @Max(86400000) long monitoringIntervalMs,
                                @Min(1) @Max(10) int failureThreshold) {}
    public record ServiceResponse(Long id,String name,String description,String endpointUrl,
                                  long monitoringIntervalMs,int failureThreshold,String status,
                                  Instant createdAt,Instant lastHeartbeatAt,Instant lastSuccessAt,
                                  String apiKey) {}
    public record HeartbeatRequest(@NotBlank @Pattern(regexp="(?i)UP|HEALTHY|DEGRADED|DOWN") String status,
                                   @Min(0) @Max(3600000) Long responseTimeMs,
                                   @Size(max=4000) String metadata) {}
}
