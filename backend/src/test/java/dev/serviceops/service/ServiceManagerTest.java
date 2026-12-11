package dev.serviceops.service;

import dev.serviceops.dto.ServiceDtos.HeartbeatRequest;
import dev.serviceops.entity.Incident;
import dev.serviceops.entity.MonitoredService;
import dev.serviceops.exception.Exceptions.ApiException;
import dev.serviceops.integration.WebhookService;
import dev.serviceops.model.IncidentStatus;
import dev.serviceops.model.ServiceStatus;
import dev.serviceops.repository.HeartbeatRepository;
import dev.serviceops.repository.IncidentRepository;
import dev.serviceops.repository.ServiceRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class ServiceManagerTest {
    private ServiceRepository services;
    private HeartbeatRepository heartbeats;
    private IncidentRepository incidents;
    private WebhookService webhooks;
    private ServiceManager manager;

    @BeforeEach
    void setUp(){
        services=mock(ServiceRepository.class);
        heartbeats=mock(HeartbeatRepository.class);
        incidents=mock(IncidentRepository.class);
        webhooks=mock(WebhookService.class);
        manager=new ServiceManager(services,heartbeats,incidents,webhooks,new SimpleMeterRegistry());
    }

    @Test
    void validHeartbeatResolvesActiveIncident(){
        String key="random-service-key";
        MonitoredService service=new MonitoredService();
        service.setId(5L);
        service.setApiKeyHash(sha256(key));
        service.setStatus(ServiceStatus.DOWN);
        Incident incident=new Incident();
        incident.setService(service);
        incident.setStatus(IncidentStatus.OPEN);
        when(services.findById(5L)).thenReturn(Optional.of(service));
        when(incidents.findByServiceAndStatusNot(service,IncidentStatus.RESOLVED)).thenReturn(Optional.of(incident));

        manager.heartbeat(5L,key,new HeartbeatRequest("UP",25L,null));

        assertEquals(ServiceStatus.HEALTHY,service.getStatus());
        assertEquals(IncidentStatus.RESOLVED,incident.getStatus());
        assertNotNull(incident.getResolvedAt());
        verify(heartbeats).save(any());
        verify(incidents).save(incident);
        verify(webhooks).sendAsync("incident.resolved",incident);
    }

    @Test
    void invalidApiKeyDoesNotPersistHeartbeat(){
        MonitoredService service=new MonitoredService();
        service.setId(5L);
        service.setApiKeyHash(sha256("actual-key"));
        when(services.findById(5L)).thenReturn(Optional.of(service));

        assertThrows(ApiException.class,()->manager.heartbeat(5L,"wrong-key",new HeartbeatRequest("UP",1L,null)));

        verifyNoInteractions(heartbeats);
        verify(incidents,never()).findByServiceAndStatusNot(eq(service),any());
    }

    private String sha256(String value){
        try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}
        catch(Exception ex){throw new AssertionError(ex);}
    }
}
