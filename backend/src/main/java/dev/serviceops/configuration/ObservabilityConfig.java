package dev.serviceops.configuration;

import dev.serviceops.model.ServiceStatus;
import dev.serviceops.repository.IncidentRepository;
import dev.serviceops.repository.ServiceRepository;
import dev.serviceops.model.IncidentStatus;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.aop.TimedAspect;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import jakarta.annotation.PostConstruct;

@Configuration
public class ObservabilityConfig {
    private final MeterRegistry registry;
    private final ServiceRepository services;
    private final IncidentRepository incidents;
    public ObservabilityConfig(MeterRegistry registry,ServiceRepository services,IncidentRepository incidents){
        this.registry=registry;this.services=services;this.incidents=incidents;
    }
    @Bean
    TimedAspect timedAspect(){return new TimedAspect(registry);}

    @PostConstruct
    public void register(){
        Gauge.builder("serviceops.services.active",services::count).description("Active monitored services").register(registry);
        Gauge.builder("serviceops.services.healthy",()->services.countByStatus(ServiceStatus.HEALTHY))
                .description("Healthy services").register(registry);
        Gauge.builder("serviceops.services.degraded",()->services.countByStatus(ServiceStatus.DEGRADED))
                .description("Degraded services").register(registry);
        Gauge.builder("serviceops.services.down",()->services.countByStatus(ServiceStatus.DOWN))
                .description("Down services").register(registry);
        Gauge.builder("serviceops.incidents.active",()->incidents.countByStatusNot(IncidentStatus.RESOLVED))
                .description("Active incidents").register(registry);
    }
}
