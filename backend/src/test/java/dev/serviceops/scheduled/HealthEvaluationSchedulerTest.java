package dev.serviceops.scheduled;

import dev.serviceops.entity.MonitoredService;
import dev.serviceops.integration.WebhookService;
import dev.serviceops.model.ServiceStatus;
import dev.serviceops.repository.IncidentRepository;
import dev.serviceops.repository.ServiceRepository;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class HealthEvaluationSchedulerTest {
    @Test void missingHeartbeatMarksServiceDownAndCreatesOneIncident(){
        ServiceRepository services=mock(ServiceRepository.class);
        IncidentRepository incidents=mock(IncidentRepository.class);
        WebhookService webhooks=mock(WebhookService.class);
        MonitoredService s=new MonitoredService(); s.setId(1L); s.setName("API"); s.setMonitoringIntervalMs(1000);
        s.setFailureThreshold(2); s.setCreatedAt(Instant.now().minusSeconds(10)); s.setStatus(ServiceStatus.HEALTHY);
        when(services.findAllForHealthEvaluation()).thenReturn(List.of(s));
        when(incidents.findByServiceAndStatusNot(eq(s),any())).thenReturn(java.util.Optional.empty());
        HealthEvaluationScheduler scheduler=new HealthEvaluationScheduler(services,incidents,webhooks);
        scheduler.evaluate();
        assertEquals(ServiceStatus.DOWN,s.getStatus());
        verify(incidents,atLeastOnce()).save(argThat(i->i.getService()==s));
    }
}
