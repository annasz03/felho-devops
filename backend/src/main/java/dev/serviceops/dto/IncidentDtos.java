package dev.serviceops.dto;
import dev.serviceops.model.IncidentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
public class IncidentDtos {
    public record CommentRequest(@NotBlank @Size(max=2000) String body) {}
    public record IncidentResponse(Long id,Long serviceId,String serviceName,String title,
                                   String description,String severity,IncidentStatus status,
                                   Instant openedAt,Instant acknowledgedAt,Instant resolvedAt) {}
    public record CommentResponse(Long id,String author,String body,Instant createdAt) {}
}
