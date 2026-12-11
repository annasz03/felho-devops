package dev.serviceops.repository;

import dev.serviceops.entity.MonitoredService;
import dev.serviceops.entity.User;
import dev.serviceops.model.Role;
import dev.serviceops.model.ServiceStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@ActiveProfiles("test")
class ServiceRepositoryTest {
    @Autowired private UserRepository users;
    @Autowired private ServiceRepository services;

    @Test
    void ownerScopedServiceQueryReturnsOnlyOwnedRecords(){
        User first=user("first@example.com");
        User second=user("second@example.com");
        MonitoredService service=new MonitoredService();
        service.setOwner(first);
        service.setName("Billing API");
        service.setEndpointUrl("https://example.com/health");
        service.setMonitoringIntervalMs(10000);
        service.setFailureThreshold(2);
        service.setStatus(ServiceStatus.HEALTHY);
        service.setApiKeyHash("hashed-key");
        services.save(service);

        assertEquals(1,services.findByOwnerId(first.getId()).size());
        assertEquals(0,services.findByOwnerId(second.getId()).size());
        assertEquals(0,services.findByIdAndOwnerId(service.getId(),second.getId()).stream().count());
        assertEquals(1,services.findAllForHealthEvaluation().size());
    }

    private User user(String email){
        User user=new User();
        user.setEmail(email);
        user.setPasswordHash("test-password-hash");
        user.setRole(Role.USER);
        return users.save(user);
    }
}
