package dev.serviceops;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class ServiceOpsApplication {
    public static void main(String[] args) {
        SpringApplication.run(ServiceOpsApplication.class, args);
    }
}
