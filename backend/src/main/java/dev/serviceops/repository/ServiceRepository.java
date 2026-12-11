package dev.serviceops.repository;
import dev.serviceops.entity.MonitoredService;
import dev.serviceops.model.ServiceStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;
public interface ServiceRepository extends JpaRepository<MonitoredService, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from MonitoredService s")
    List<MonitoredService> findAllForHealthEvaluation();
    List<MonitoredService> findByOwnerId(Long ownerId);
    Optional<MonitoredService> findByIdAndOwnerId(Long id, Long ownerId);
    long countByOwnerId(Long ownerId);
    long countByOwnerIdAndStatus(Long ownerId, ServiceStatus status);
    long countByStatus(ServiceStatus status);
}
