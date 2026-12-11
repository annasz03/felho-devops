package dev.serviceops.integration;

import dev.serviceops.entity.Incident;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

@Service
public class WebhookService {
    private static final Logger log=LoggerFactory.getLogger(WebhookService.class);
    private final String webhookUrl;
    private final Counter failures;
    private final RestClient client;
    private final ExecutorService executor=new ThreadPoolExecutor(1,2,30,TimeUnit.SECONDS,
            new ArrayBlockingQueue<>(100),r->{Thread t=new Thread(r,"serviceops-webhook");t.setDaemon(true);return t;},
            new ThreadPoolExecutor.AbortPolicy());

    public WebhookService(@Value("${WEBHOOK_URL:}") String webhookUrl,MeterRegistry registry){
        this.webhookUrl=webhookUrl;
        this.failures=registry.counter("serviceops.webhook.delivery.failures");
        var httpClient=HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
        var requestFactory=new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(3));
        this.client=RestClient.builder().requestFactory(requestFactory).build();
    }

    public void sendAsync(String event,Incident incident){
        if(webhookUrl==null || webhookUrl.isBlank()) return;
        Map<String,Object> body=Map.of("event",event,"timestamp",Instant.now().toString(),
                "service",Map.of("id",incident.getService().getId(),"name",incident.getService().getName()),
                "incident",Map.of("id",incident.getId(),"status",incident.getStatus().name(),"severity",incident.getSeverity().name()));
        try{executor.execute(()->sendWithRetry(event,body,3));}
        catch(RejectedExecutionException ex){
            failures.increment();
            log.warn("Webhook delivery queue is full: event={}",event);
        }
    }

    private void sendWithRetry(String event,Map<String,Object> body,int attempts){
        for(int attempt=1;attempt<=attempts;attempt++){
            try{
                client.post().uri(webhookUrl).contentType(MediaType.APPLICATION_JSON).body(body).retrieve().toBodilessEntity();
                return;
            }catch(Exception ex){
                if(attempt<attempts){
                    try{Thread.sleep(250L*attempt);}catch(InterruptedException interrupted){
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }
        failures.increment();
        log.warn("Webhook delivery failed after retries: event={}",event);
    }

    @PreDestroy
    void shutdown(){executor.shutdown();}
}
