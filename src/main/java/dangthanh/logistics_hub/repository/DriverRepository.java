package dangthanh.logistics_hub.repository;

import dangthanh.logistics_hub.entity.DriverProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DriverRepository extends JpaRepository<DriverProfile,Long> {
}
