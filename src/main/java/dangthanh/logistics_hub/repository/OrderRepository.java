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
    // Khóa đơn trong giao dịch: hai lần xác nhận đồng thời không thể phát cùng một bước hai lần.
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Order o where o.orderId = :id")
    Optional<Order> findForUpdate(@Param("id") Long id);

    List<Order> findAllByStatusAndDriverprofileIsNull(String status); // tìm kiếm các order có status là PENDING và chưa có tài xế là driverisnull "

    List<Order> findAllByDriverprofile_User_PhoneNumber(String Phonenumber); // kiếm các đơn hàng theo tài xế

    List<Order> findByStatusAndDriverprofile_User_PhoneNumber(String status,String Phonenumber); //kiếm order theo status

    // ✏️ MỚI: lấy tất cả đơn do 1 sender tạo (Order.user là người tạo đơn), mới nhất lên đầu
    // Spring Data tự sinh câu truy vấn từ TÊN hàm: findAllBy + User_PhoneNumber (Order.user.phoneNumber = tham số)
    // + OrderByCreatedAtDesc (sắp xếp theo createdAt giảm dần). Không cần viết SQL.
    List<Order> findAllByUser_PhoneNumberOrderByCreatedAtDesc(String phonenumber);

    // ✏️ SỬA (3 query dưới): 'COMPLETED' -> 'DELIVERED'. Trạng thái cuối mà OrderService gán là DELIVERED,
    // không có chỗ nào gán COMPLETED nên trước đây thu nhập / số chuyến của tài xế luôn = 0
    // hàm tính tổng tiền đã giao theo tháng
    // @Query viết câu truy vấn JPQL (viết theo tên class/field Java như Order, o.payment, không phải tên bảng/cột SQL;
    // nếu thêm nativeQuery = true thì mới viết SQL thuần). :phonenumber, :month, :year là tham số có tên,
    // được gán giá trị từ @Param cùng tên ở hàm bên dưới.
    @Query("SELECT SUM(o.payment) FROM Order o " +
            "WHERE o.driverprofile.user.phoneNumber = :phonenumber " +
            "AND o.status = 'DELIVERED' " +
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
            "AND o.status = 'DELIVERED' "+
            "AND MONTH(o.deliveredAt) = :month "+
            "AND YEAR(o.deliveredAt) = :year"
    )
    Long total_order_month (@Param("phonenumber") String phonenumber,
                              @Param("month") int month,
                              @Param("year") int year);

    // hàm tính tổng chuyến
    @Query("SELECT COUNT(o.orderId) FROM Order o " +
            "WHERE o.driverprofile.user.phoneNumber= :phonenumber "+
            "AND o.status = 'DELIVERED' "
    )
    Long total_trip (@Param("phonenumber") String phonenumber);

    // ✏️ MỚI: điểm đánh giá trung bình của tài xế (null nếu chưa có đánh giá). CAST để SQL Server không chia nguyên
    // Giải thích: AVG trên cột số nguyên trong SQL Server có thể ra kết quả làm tròn (vd 4.5 thành 4),
    // nên ép (CAST) rating sang Double trước khi lấy trung bình. "o.rating IS NOT NULL" bỏ qua các đơn chưa được đánh giá.
    @Query("SELECT AVG(CAST(o.rating AS Double)) FROM Order o " +
            "WHERE o.driverprofile.user.phoneNumber = :phonenumber " +
            "AND o.rating IS NOT NULL")
    Double average_rating(@Param("phonenumber") String phonenumber);

    // ✏️ MỚI: đếm số lượt đánh giá của tài xế (đi kèm điểm trung bình ở trên, vd "4.8 sao / 12 lượt")
    @Query("SELECT COUNT(o.orderId) FROM Order o " +
            "WHERE o.driverprofile.user.phoneNumber = :phonenumber " +
            "AND o.rating IS NOT NULL")
    Long rating_count(@Param("phonenumber") String phonenumber);
}
