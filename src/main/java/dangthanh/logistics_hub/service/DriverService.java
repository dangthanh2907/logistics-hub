package dangthanh.logistics_hub.service;

import dangthanh.logistics_hub.dto.DriverEarningsDTO;
import dangthanh.logistics_hub.entity.DriverProfile;
import dangthanh.logistics_hub.entity.User;
import dangthanh.logistics_hub.repository.DriverRepository;
import dangthanh.logistics_hub.repository.OrderRepository;
import dangthanh.logistics_hub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class DriverService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private OrderRepository orderRepository;

    public DriverEarningsDTO getTotalmoney (){
        LocalDate now = LocalDate.now();
        int month_now  = now.getMonthValue();
        int year_now = now.getYear();
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication(); // lấy phần thông tin ở trogn security
        String phonenumber = authentication.getName();// lấy  Phonenumber
        User user = userRepository.findByPhoneNumber(phonenumber).orElseThrow(() -> new RuntimeException("Không tìm thấy driver bằng phonenumber"));
        //DriverProfile driverProfile = driverRepository.findByUser_PhoneNumber(phonenumber).orElseThrow(() -> new RuntimeException("Không tìm thấy driver bằng phonenumber"));
        BigDecimal totalEarnings = orderRepository.total_money_month(user.getPhoneNumber(),month_now,year_now);
        if (totalEarnings == null) {
            totalEarnings = BigDecimal.ZERO;
        }

        Long total_trip = orderRepository.total_trip(user.getPhoneNumber());
        Long completedTrips = orderRepository.total_order_month(user.getPhoneNumber(),month_now,year_now);

        return DriverEarningsDTO.builder()
                .month(month_now)
                .year(year_now)
                .totalEarnings(totalEarnings)
                .completedTrips(completedTrips)
                .total_trip(total_trip)
                // ✏️ MỚI: thêm thống kê đánh giá của tài xế: điểm sao trung bình và tổng số lượt đánh giá,
                //   tính bằng query trong OrderRepository (chỉ tính các đơn người gửi đã chấm sao)
                .averageRating(orderRepository.average_rating(user.getPhoneNumber()))
                .ratingCount(orderRepository.rating_count(user.getPhoneNumber()))
                .build();
    }













    // ✏️ MỚI: tài xế bật/tắt trực ca. online=true -> AVAILABLE, false -> OFFLINE.
    // Không cho đổi khi đang BUSY (đang chở đơn), BUSY chỉ được trả về AVAILABLE khi giao xong.
    public String updateWorkStatus(boolean online){
        // ✏️ MỚI: SecurityContextHolder = nơi Spring Security giữ thông tin người đang đăng nhập (lấy từ JWT);
        //   getName() trả về SĐT của tài xế -> ta chỉ đổi trạng thái của CHÍNH MÌNH, không nhận id từ client.
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String phonenumber = authentication.getName();
        // ✏️ MỚI: tìm hồ sơ tài xế theo SĐT; Optional.orElseThrow = có thì lấy, không có thì ném lỗi
        DriverProfile driverProfile = driverRepository.findByUser_PhoneNumber(phonenumber)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy hồ sơ tài xế"));
        // ✏️ MỚI: đang BUSY (đang chở đơn) thì cấm đổi, nếu cho tắt trực ca giữa chừng sẽ làm hỏng luồng giao hàng.
        //   Viết "BUSY".equals(x) thay vì x.equals("BUSY") để không bị NullPointerException khi x là null.
        if ("BUSY".equals(driverProfile.getStatus_work())) {
            throw new RuntimeException("Bạn đang có đơn chưa giao xong, không thể đổi trạng thái trực ca");
        }
        // ✏️ MỚI: toán tử ba ngôi: online = true -> "AVAILABLE" (sẵn sàng nhận đơn), false -> "OFFLINE" (nghỉ, không nhận đơn)
        driverProfile.setStatus_work(online ? "AVAILABLE" : "OFFLINE");
        // ✏️ MỚI: save() lưu xuống DB và trả về bản đã lưu; ta trả trạng thái mới để app hiển thị
        return driverRepository.save(driverProfile).getStatus_work();
    }

//    // hàm tạo driver
//    public DriverProfile create_driver(DriverProfile driverProfile){
//        return driverRepository.save(driverProfile);
//    }
//
//    // hàm lấy all driver
//    public List<DriverProfile> getAll_driver(){
//        return driverRepository.findAll();
//    }


//    //hàm cập nhật driver
//    public DriverProfile update_driver(Long id, DriverProfile driverProfile){
//        DriverProfile existing = driverRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy user với id: "+ id));
//    }
}
