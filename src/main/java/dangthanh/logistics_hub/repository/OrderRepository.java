package dangthanh.logistics_hub.repository;

import dangthanh.logistics_hub.entity.Order;
import dangthanh.logistics_hub.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order,Long> {
    List<Order> findAllByStatusAndDriverprofileIsNull(String status); // tìm kiếm các order có status là PENDING và chưa có tài xế là driverisnull "

    List<Order> findAllByDriverprofile_User_PhoneNumber(String Phonenumber); // kiếm các đơn hàng theo tài xế

    List<Order> findByStatusAndDriverprofile_User_PhoneNumber(String status,String Phonenumber); //kiếm order theo status



    // hàm tính tổng tiền đã giao theo tháng
    @Query("SELECT SUM(o.payment) FROM Order o " +
            "WHERE o.driverprofile.user.phoneNumber = :phonenumber " +
            "AND o.status = 'COMPLETED' " +
            "AND MONTH(o.deliveredAt) = :month " +
            "AND YEAR(o.deliveredAt) = :year")
    BigDecimal total_money_month(
            @Param("phonenumber") String phonenumber,
            @Param("month") int month,
            @Param("year") int year
    );

    // hàm tính số lượng đơn theo tháng
    @Query("SELECT COUNT(o.orderId) FROM Order o " +
            "WHERE o.driverprofile.user.phoneNumber= :phonenumber "+
            "AND o.status = 'COMPLETED' "+
            "AND MONTH(o.deliveredAt) = :month "+
            "AND YEAR(o.deliveredAt) = :year"
    )
    Long total_order_month (@Param("phonenumber") String phonenumber,
                              @Param("month") int month,
                              @Param("year") int year);

    // hàm tính tổng chuyến
    @Query("SELECT COUNT(o.orderId) FROM Order o " +
            "WHERE o.driverprofile.user.phoneNumber= :phonenumber "+
            "AND o.status = 'COMPLETED' "
    )
    Long total_trip (@Param("phonenumber") String phonenumber);
}
