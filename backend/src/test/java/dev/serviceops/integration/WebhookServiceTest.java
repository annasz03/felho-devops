package dev.serviceops.integration;

import com.sun.net.httpserver.HttpServer;
import dev.serviceops.entity.Incident;
import dev.serviceops.entity.MonitoredService;
import dev.serviceops.model.IncidentSeverity;
import dev.serviceops.model.IncidentStatus;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WebhookServiceTest {
    private HttpServer server;
    private WebhookService webhooks;

    @AfterEach
    void stop(){
        if(webhooks!=null) webhooks.shutdown();
        if(server!=null) server.stop(0);
    }

    @Test
    void retriesFailedDeliveryAndIncrementsFailureMetric() throws Exception {
        AtomicInteger attempts=new AtomicInteger();
        server=HttpServer.create(new InetSocketAddress("127.0.0.1",0),0);
        server.createContext("/events",exchange->{
            attempts.incrementAndGet();
            exchange.sendResponseHeaders(503,-1);
            exchange.close();
        });
        server.start();
        var registry=new SimpleMeterRegistry();
        webhooks=new WebhookService("http://127.0.0.1:"+server.getAddress().getPort()+"/events",registry);

        MonitoredService service=new MonitoredService();
        service.setId(12L);
        service.setName("Payments");
        Incident incident=new Incident();
        incident.setId(40L);
        incident.setService(service);
        incident.setStatus(IncidentStatus.OPEN);
        incident.setSeverity(IncidentSeverity.HIGH);
        webhooks.sendAsync("incident.created",incident);

        long deadline=System.nanoTime()+5_000_000_000L;
        while(attempts.get()<3 && System.nanoTime()<deadline) Thread.sleep(25);
        assertEquals(3,attempts.get());
        assertEquals(1.0,registry.get("serviceops.webhook.delivery.failures").counter().count());
    }
}
