package dev.serviceops.repository;
import dev.serviceops.entity.Heartbeat;
import dev.serviceops.entity.MonitoredService;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface HeartbeatRepository extends JpaRepository<Heartbeat, Long> {
    List<Heartbeat> findTop100ByServiceOrderByReceivedAtDesc(MonitoredService service);
}
