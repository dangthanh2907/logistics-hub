package dangthanh.logistics_hub.repository;

import dangthanh.logistics_hub.entity.Order;
import dangthanh.logistics_hub.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order,Long> {
}
