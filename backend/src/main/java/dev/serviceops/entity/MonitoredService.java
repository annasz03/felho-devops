package dev.serviceops.entity;

import dev.serviceops.model.ServiceStatus;
import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="monitored_services")
public class MonitoredService {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="owner_id", nullable=false) private User owner;
    @Column(nullable=false) private String name;
    private String description;
    @Column(name="endpoint_url", nullable=false) private String endpointUrl;
    @Column(name="monitoring_interval_ms", nullable=false) private long monitoringIntervalMs;
    @Column(name="failure_threshold", nullable=false) private int failureThreshold;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private ServiceStatus status = ServiceStatus.HEALTHY;
    @Column(name="api_key_hash", nullable=false) private String apiKeyHash;
    @Column(name="created_at", nullable=false) private Instant createdAt = Instant.now();
    @Column(name="last_heartbeat_at") private Instant lastHeartbeatAt;
    @Column(name="last_success_at") private Instant lastSuccessAt;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public User getOwner(){return owner;} public void setOwner(User v){owner=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public String getEndpointUrl(){return endpointUrl;} public void setEndpointUrl(String v){endpointUrl=v;}
    public long getMonitoringIntervalMs(){return monitoringIntervalMs;} public void setMonitoringIntervalMs(long v){monitoringIntervalMs=v;}
    public int getFailureThreshold(){return failureThreshold;} public void setFailureThreshold(int v){failureThreshold=v;}
    public ServiceStatus getStatus(){return status;} public void setStatus(ServiceStatus v){status=v;}
    public String getApiKeyHash(){return apiKeyHash;} public void setApiKeyHash(String v){apiKeyHash=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
    public Instant getLastHeartbeatAt(){return lastHeartbeatAt;} public void setLastHeartbeatAt(Instant v){lastHeartbeatAt=v;}
    public Instant getLastSuccessAt(){return lastSuccessAt;} public void setLastSuccessAt(Instant v){lastSuccessAt=v;}
}
