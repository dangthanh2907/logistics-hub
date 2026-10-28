package dangthanh.logistics_hub.repository;

import dangthanh.logistics_hub.entity.Order;
import dangthanh.logistics_hub.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order,Long> {
    List<Order> findAllByStatusAndDriverprofileIsNull(String status); // tìm kiếm các order có status là PENDING và chưa có tài xế là driverisnull "

    List<Order> findAllByDriverprofile_User_PhoneNumber(String Phonenumber); // kiếm các đơn hàng theo tài xế

    List<Order> findByStatusAndDriverprofile_User_PhoneNumber(String status,String Phonenumber); //kiếm order theo status
}
