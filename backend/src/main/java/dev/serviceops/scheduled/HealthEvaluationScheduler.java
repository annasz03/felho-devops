package dev.serviceops.scheduled;

import dev.serviceops.entity.Incident;
import dev.serviceops.entity.MonitoredService;
import dev.serviceops.model.IncidentSeverity;
import dev.serviceops.model.IncidentStatus;
import dev.serviceops.model.ServiceStatus;
import dev.serviceops.repository.IncidentRepository;
import dev.serviceops.repository.ServiceRepository;
import dev.serviceops.integration.WebhookService;
import io.micrometer.core.annotation.Timed;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Component
public class HealthEvaluationScheduler {
    private final ServiceRepository services;
    private final IncidentRepository incidents;
    private final WebhookService webhooks;
    public HealthEvaluationScheduler(ServiceRepository services,IncidentRepository incidents,WebhookService webhooks){
        this.services=services;this.incidents=incidents;this.webhooks=webhooks;
    }
    @Timed(value="serviceops.health.evaluation",description="Health evaluation duration")
    @Scheduled(fixedDelayString="${monitor.evaluation-interval-ms:5000}")
    @Transactional
    public void evaluate(){
        Instant now=Instant.now();
        for(MonitoredService s:services.findAllForHealthEvaluation()){
            Instant reference=s.getLastHeartbeatAt()!=null?s.getLastHeartbeatAt():s.getCreatedAt();
            long missedMs=now.toEpochMilli()-reference.toEpochMilli();
            long degradedAfter=s.getMonitoringIntervalMs()*Math.max(1,s.getFailureThreshold()/2);
            long downAfter=s.getMonitoringIntervalMs()*s.getFailureThreshold();
            if(missedMs<=degradedAfter){
                recoverIfNeeded(s);
            } else if(missedMs<=downAfter){
                s.setStatus(ServiceStatus.DEGRADED);
                services.save(s);
            } else {
                s.setStatus(ServiceStatus.DOWN); services.save(s);
                boolean active=incidents.findByServiceAndStatusNot(s,IncidentStatus.RESOLVED).isPresent();
                if(!active){
                    Incident i=new Incident(); i.setService(s); i.setTitle("Service "+s.getName()+" is unavailable");
                    i.setDescription("No heartbeat received within the configured failure threshold.");
                    i.setSeverity(IncidentSeverity.HIGH); i.setStatus(IncidentStatus.OPEN); i.setOpenedAt(now);
                    incidents.save(i); webhooks.sendAsync("incident.created",i);
                }
            }
        }
    }
    private void recoverIfNeeded(MonitoredService s){
        if(s.getStatus()!=ServiceStatus.HEALTHY){
            s.setStatus(ServiceStatus.HEALTHY);
            incidents.findByServiceAndStatusNot(s,IncidentStatus.RESOLVED).ifPresent(i->{
                i.setStatus(IncidentStatus.RESOLVED); i.setResolvedAt(Instant.now()); incidents.save(i); webhooks.sendAsync("incident.resolved",i);
            });
            services.save(s);
        }
    }
}
