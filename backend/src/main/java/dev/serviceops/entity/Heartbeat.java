package dev.serviceops.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="heartbeats")
public class Heartbeat {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="service_id", nullable=false) private MonitoredService service;
    @Column(name="received_at", nullable=false) private Instant receivedAt = Instant.now();
    @Column(nullable=false) private String status;
    @Column(name="response_time_ms") private Long responseTimeMs;
    private String metadata;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public MonitoredService getService(){return service;} public void setService(MonitoredService v){service=v;}
    public Instant getReceivedAt(){return receivedAt;} public void setReceivedAt(Instant v){receivedAt=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Long getResponseTimeMs(){return responseTimeMs;} public void setResponseTimeMs(Long v){responseTimeMs=v;}
    public String getMetadata(){return metadata;} public void setMetadata(String v){metadata=v;}
}
