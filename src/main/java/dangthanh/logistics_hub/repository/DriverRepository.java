package dangthanh.logistics_hub.repository;

import dangthanh.logistics_hub.entity.DriverProfile;
import dangthanh.logistics_hub.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DriverRepository extends JpaRepository<DriverProfile,Long> {
    Optional<DriverProfile> findByUser_PhoneNumber(String phoneNumber); // hafm tìm driver theo Phonenumber để lấy id driver
    Optional<DriverProfile> findByUser(User user); // tìm prifile dựa trên user
}
