package dangthanh.logistics_hub.service;

import dangthanh.logistics_hub.dto.OrderResponseDTO;
import dangthanh.logistics_hub.entity.DriverProfile;
import dangthanh.logistics_hub.entity.Order;
import dangthanh.logistics_hub.entity.User;
import dangthanh.logistics_hub.repository.DriverRepository;
import dangthanh.logistics_hub.repository.OrderRepository;
import dangthanh.logistics_hub.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class OrderService {
    @Autowired
    //gọi repository để làm việc với database
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;
    // gọi repository
    @Autowired
    private DriverRepository driverRepository;
    // hàm tạo order
    public Order createOrder (Order order ){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication(); // SecurityContextHolder class của Spring Security dùng để truy cập SecurityContext của request hiện tại.
        String username = authentication.getName(); // ấy username của người tạo đơn
        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy User"));
        order.setUser(user);
        return orderRepository.save(order); // lưu order
    }


    //hàm lấy các order cho admin
    public List<Order> getALLorder (){
        return orderRepository.findAll();
    }


    //hàm lấy order theo id driver
    public List<OrderResponseDTO> getALLorder_dto (){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication(); // lấy phần nội dung cảu auth, đã lưu ở phần security
        String username = authentication.getName(); // lấy phaanf username ra

         List<Order> orders =  orderRepository.findAllByDriverprofile_User_Username(username);
         return orders.stream().map(order -> cenvertOrder(order)).toList();
    }

    //hàm lấy các order chưa có tài xế nhận và status = PENDING
    public List<OrderResponseDTO> getavailableOrder(){
        List<Order> orders = orderRepository.findAllByStatusAndDriverprofileIsNull("PENDING");      // gọi hàm từ repositoty lên để kiếm
        return orders.stream().map(order -> cenvertOrder(order)).toList(); // list không có map nên phải dùng stream để có map và gọi hàm convert để chuyển qua iểu dto
    }


    //hàm thay đổi status khi taif xế nhận đơn hàng
    @Transactional //transaction để khoá chéo khi mà thay đổi traạng thái
    public OrderResponseDTO assignDriver(Long orderId){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication(); //lấy phần nội dung của auth, đã lưu ở phần security
        String username = authentication.getName(); // ấy username của driver
        //System.out.println("Tên của thằng driver là:"+authentication.getName());
        DriverProfile driverProfile = driverRepository.findByUser_Username(username).orElseThrow(() -> new RuntimeException("Không tìm thấy driver bằng username"));// lấy thông tin của driver đó
        System.out.println("Thông tin của thằng driver là:"+driverProfile);
        Order order = orderRepository.findById(orderId).orElseThrow(()-> new RuntimeException("Không tìm thấy đơn hàng"));
        if(order.getDriverprofile() != null || !order.getStatus().equals("PENDING")) {
            throw new RuntimeException("Đơn hàng đã có tài xế ");
        }
        if(driverProfile.getLicensePlace() == null){
            throw  new RuntimeException("Tài xế chưa có giấy phép lái xe");
        }
        if(driverProfile.getStatus_work().equals("BUSY") == true){
            throw new RuntimeException("Tài xế đang bận giao đơn khác, không thể nhận đơn");
        }
        driverProfile.setStatus_work("BUSY");

        order.setDriverprofile(driverProfile);
        order.setAssignedAt(LocalDateTime.now()); // gán giờ dô
        order.setStatus("ASSIGNED");

        Order orderdto = orderRepository.save(order);
        return cenvertOrder(orderdto);
    }

    // hàm thay đổi trạng thái từ assign sang đã đến nơi lấy ARRIVED_PICKUP
    @Transactional
    public OrderResponseDTO changestatusArrived_pickingup(Long orderId){
        Order order = orderRepository.findById(orderId).orElseThrow(()-> new RuntimeException("Không tìm thấy đơn hàng"));
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication(); // lấy phần thông tin ở trogn security
        String username = authentication.getName();// lấy  username
        DriverProfile driverProfile = driverRepository.findByUser_Username(username).orElseThrow(() -> new RuntimeException("Không tìm thấy driver bằng username"));
        // kiểm tra xem đơn hàng có phải của tài xế hay không
        if(order.getDriverprofile() == null || !order.getDriverprofile().getDriveid().equals(driverProfile.getDriveid())){
            throw new RuntimeException("Đơn hàng không thuộc về tài xế này");
        }

        //kiểm tra đơn hàng xem có đúng trạng thái asign không
        if(!order.getStatus().equals("ASSIGNED")){
            throw new RuntimeException("Đơn hàng không ở trạng thái đã nhận");
        }

        order.setStatus("ARRIVED_PICKUP");

        Order orderdto = orderRepository.save(order);
        return cenvertOrder(orderdto);
    }

    // hàm lấy thông tin để chuyển qua dto
    private OrderResponseDTO cenvertOrder (Order order){
        OrderResponseDTO dto = OrderResponseDTO.builder()
                .orderId(order.getOrderId())
                .trackingNumber(order.getTrackingNumber())
                .itemDescription(order.getItemDescription())
                .recipientName(order.getRecipientName())
                .recipientPhone(order.getRecipientPhone())
                .recipientAddress(order.getRecipientAddress())
                .codAmount(order.getCodAmount())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .assignedAt(order.getAssignedAt())
                .arrivedPickupAt(order.getArrivedPickupAt())
                .pickedUpAt(order.getPickedUpAt())
                .arrivedDeliveryAt(order.getArrivedDeliveryAt())
                .deliveredAt(order.getDeliveredAt())
                .senderName(order.getUser().getUsername())
                .senderPhone(order.getUser().getPhoneNumber())
                .senderAddress(order.getUser().getAddress())
                .note(order.getNote())
                .weight(order.getWeight())
                .build();

        if(order.getDriverprofile() != null ){
            dto.setDriverName(order.getDriverprofile().getUser().getUsername());
            dto.setDriverPhone(order.getDriverprofile().getUser().getPhoneNumber());
            dto.setDriverLicensePlate(order.getDriverprofile().getLicensePlace());
        }
        return dto;
    }
}
