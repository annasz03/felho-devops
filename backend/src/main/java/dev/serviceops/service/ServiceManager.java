package dev.serviceops.service;

import dev.serviceops.dto.ServiceDtos.*;
import dev.serviceops.entity.Heartbeat;
import dev.serviceops.entity.MonitoredService;
import dev.serviceops.entity.User;
import dev.serviceops.entity.Incident;
import dev.serviceops.exception.Exceptions.ApiException;
import dev.serviceops.model.IncidentSeverity;
import dev.serviceops.model.IncidentStatus;
import dev.serviceops.model.ServiceStatus;
import dev.serviceops.repository.*;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class ServiceManager {
    private final ServiceRepository services; private final HeartbeatRepository heartbeats;
    private final IncidentRepository incidents;
    private final dev.serviceops.integration.WebhookService webhooks;
    private final SecureRandom random=new SecureRandom();
    private final MeterRegistry metrics;
    public ServiceManager(ServiceRepository services,HeartbeatRepository heartbeats,
                          IncidentRepository incidents,dev.serviceops.integration.WebhookService webhooks,
                          MeterRegistry metrics){
        this.services=services;this.heartbeats=heartbeats;
        this.incidents=incidents;this.webhooks=webhooks;
        this.metrics=metrics;
    }
    @Transactional
    public ServiceResponse create(User owner,CreateRequest r){
        MonitoredService s=new MonitoredService(); s.setOwner(owner); s.setName(r.name()); s.setDescription(r.description());
        s.setEndpointUrl(r.endpointUrl()); s.setMonitoringIntervalMs(r.monitoringIntervalMs()); s.setFailureThreshold(r.failureThreshold());
        byte[] keyBytes=new byte[32]; random.nextBytes(keyBytes);
        String key=Base64.getUrlEncoder().withoutPadding().encodeToString(keyBytes);
        s.setStatus(ServiceStatus.HEALTHY); s.setApiKeyHash(hash(key));
        services.save(s); return response(s,key);
    }
    public List<ServiceResponse> list(User owner){return services.findByOwnerId(owner.getId()).stream().map(s->response(s,null)).toList();}
    public ServiceResponse get(User owner,Long id){MonitoredService s=owned(owner,id); return response(s,null);}
    @Transactional
    public ServiceResponse update(User owner,Long id,UpdateRequest r){
        MonitoredService s=owned(owner,id); s.setName(r.name()); s.setDescription(r.description()); s.setEndpointUrl(r.endpointUrl());
        s.setMonitoringIntervalMs(r.monitoringIntervalMs()); s.setFailureThreshold(r.failureThreshold()); return response(services.save(s),null);
    }
    @Transactional public void delete(User owner,Long id){services.delete(owned(owner,id));}
    private MonitoredService owned(User owner,Long id){return services.findByIdAndOwnerId(id,owner.getId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Service not found")); }
    private ServiceResponse response(MonitoredService s,String key){
        return new ServiceResponse(s.getId(),s.getName(),s.getDescription(),s.getEndpointUrl(),s.getMonitoringIntervalMs(),
                s.getFailureThreshold(),s.getStatus().name(),s.getCreatedAt(),s.getLastHeartbeatAt(),s.getLastSuccessAt(),key);
    }
    @Transactional
    public void heartbeat(Long serviceId,String apiKey,HeartbeatRequest r){
        MonitoredService s=services.findById(serviceId).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Service not found"));
        if(!MessageDigest.isEqual(s.getApiKeyHash().getBytes(StandardCharsets.UTF_8),hash(apiKey).getBytes(StandardCharsets.UTF_8)))
            throw new ApiException(HttpStatus.UNAUTHORIZED,"Invalid service API key");
        String status=r.status().toUpperCase(Locale.ROOT);
        Heartbeat h=new Heartbeat(); h.setService(s); h.setStatus(status); h.setResponseTimeMs(r.responseTimeMs()); h.setMetadata(r.metadata());
        heartbeats.save(h);
        metrics.counter("serviceops.heartbeat.processed","status",status).increment();
        if(r.responseTimeMs()!=null){
            Timer.builder("serviceops.heartbeat.response.time").register(metrics)
                    .record(Duration.ofMillis(r.responseTimeMs()));
        }
        Instant now=Instant.now();
        s.setLastHeartbeatAt(now);
        if(status.equals("UP") || status.equals("HEALTHY")){
            s.setLastSuccessAt(now); s.setStatus(ServiceStatus.HEALTHY);
            services.save(s);
            incidents.findByServiceAndStatusNot(s,IncidentStatus.RESOLVED).ifPresent(incident->{
                incident.setStatus(IncidentStatus.RESOLVED);
                incident.setResolvedAt(now);
                incidents.save(incident);
                webhooks.sendAsync("incident.resolved",incident);
            });
        }else{
            s.setStatus(status.equals("DOWN")?ServiceStatus.DOWN:ServiceStatus.DEGRADED);
            services.save(s);
            if(incidents.findByServiceAndStatusNot(s,IncidentStatus.RESOLVED).isEmpty()){
                Incident incident=new Incident();
                incident.setService(s); incident.setTitle("Service "+s.getName()+" is unavailable");
                incident.setDescription("The heartbeat reported status "+status+".");
                incident.setSeverity(IncidentSeverity.HIGH); incident.setStatus(IncidentStatus.OPEN); incident.setOpenedAt(now);
                incidents.save(incident); webhooks.sendAsync("incident.created",incident);
            }
        }
    }

    private String hash(String value){
        try{
            byte[] digest=MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder out=new StringBuilder();
            for(byte b:digest) out.append(String.format("%02x",b));
            return out.toString();
        }catch(Exception ex){throw new IllegalStateException("SHA-256 unavailable",ex);}
    }
}
