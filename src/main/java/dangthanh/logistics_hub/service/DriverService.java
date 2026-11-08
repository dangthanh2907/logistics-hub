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
                .build();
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
