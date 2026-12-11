package dev.serviceops.repository;
import dev.serviceops.entity.Incident;
import dev.serviceops.entity.MonitoredService;
import dev.serviceops.model.IncidentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface IncidentRepository extends JpaRepository<Incident, Long> {
    Optional<Incident> findByServiceAndStatusNot(MonitoredService service, IncidentStatus status);
    List<Incident> findTop50ByOrderByOpenedAtDesc();
    List<Incident> findTop50ByServiceOwnerIdOrderByOpenedAtDesc(Long ownerId);
    Optional<Incident> findByIdAndServiceOwnerId(Long id, Long ownerId);
    List<Incident> findByStatusNotOrderByOpenedAtDesc(IncidentStatus status);
    long countByStatusNot(IncidentStatus status);
}
