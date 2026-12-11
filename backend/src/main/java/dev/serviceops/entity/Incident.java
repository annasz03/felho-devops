package dev.serviceops.entity;

import dev.serviceops.model.IncidentSeverity;
import dev.serviceops.model.IncidentStatus;
import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="incidents")
public class Incident {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="service_id", nullable=false) private MonitoredService service;
    @Column(nullable=false) private String title;
    private String description;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private IncidentSeverity severity;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private IncidentStatus status;
    @Column(name="opened_at", nullable=false) private Instant openedAt = Instant.now();
    @Column(name="resolved_at") private Instant resolvedAt;
    @Column(name="acknowledged_at") private Instant acknowledgedAt;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public MonitoredService getService(){return service;} public void setService(MonitoredService v){service=v;}
    public String getTitle(){return title;} public void setTitle(String v){title=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public IncidentSeverity getSeverity(){return severity;} public void setSeverity(IncidentSeverity v){severity=v;}
    public IncidentStatus getStatus(){return status;} public void setStatus(IncidentStatus v){status=v;}
    public Instant getOpenedAt(){return openedAt;} public void setOpenedAt(Instant v){openedAt=v;}
    public Instant getResolvedAt(){return resolvedAt;} public void setResolvedAt(Instant v){resolvedAt=v;}
    public Instant getAcknowledgedAt(){return acknowledgedAt;} public void setAcknowledgedAt(Instant v){acknowledgedAt=v;}
}
