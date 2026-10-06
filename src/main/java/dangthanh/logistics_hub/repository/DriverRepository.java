package dangthanh.logistics_hub.repository;

import dangthanh.logistics_hub.entity.DriverProfile;
import dangthanh.logistics_hub.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DriverRepository extends JpaRepository<DriverProfile,Long> {
    Optional<DriverProfile> findByUser_Username(String username); // hafm tìm driver theo username để lấy id driver

}
