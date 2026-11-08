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
import org.springframework.web.multipart.MultipartFile;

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

    // gọi cloudirary

    private CloudinaryService cloudinaryService;

    public OrderService(OrderRepository orderRepository,
                        UserRepository userRepository,
                        DriverRepository driverRepository,
                        CloudinaryService cloudinaryService) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.driverRepository = driverRepository;
        this.cloudinaryService = cloudinaryService;
    }
    // hàm tạo order
    public Order createOrder (Order order , MultipartFile image){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication(); // SecurityContextHolder class của Spring Security dùng để truy cập SecurityContext của request hiện tại.
        String phonenumber = authentication.getName(); // ấy Phonenumber của người tạo đơn
        User user = userRepository.findByPhoneNumber(phonenumber)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy User"));
        order.setUser(user);
        if(image != null && !image.isEmpty()){ // nếu có thì mới lưu
            String imageUrl = cloudinaryService.uploadFile(image); // gọi hàm upload ở service cloudinary dể upload
            order.setImageUrl(imageUrl); // lưu url của ảnh vào order
        }
        return orderRepository.save(order); // lưu order
    }


    //hàm lấy các order cho admin
    public List<Order> getALLorder (){
        return orderRepository.findAll();
    }


    //hàm lấy order theo id driver
    public List<OrderResponseDTO> getALLorder_dto (){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication(); // lấy phần nội dung cảu auth, đã lưu ở phần security
        String phonenumber = authentication.getName(); // lấy phaanf Phonenumber ra

         List<Order> orders =  orderRepository.findAllByDriverprofile_User_PhoneNumber(phonenumber);
         return orders.stream().map(order -> cenvertOrder(order)).toList();
    }

    //hàm lấy các order chưa có tài xế nhận và status = PENDING
    public List<OrderResponseDTO> getavailableOrder(){
        List<Order> orders = orderRepository.findAllByStatusAndDriverprofileIsNull("PENDING");      // gọi hàm từ repositoty lên để kiếm
        return orders.stream().map(order -> cenvertOrder(order)).toList(); // list không có map nên phải dùng stream để có map và gọi hàm convert để chuyển qua iểu dto
    }

    // hàm ly các order đã hoàn thành theo tài xế
    public List<OrderResponseDTO> getorderfinis(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String phonenumber = authentication.getName();
        List<Order> orders = orderRepository.findByStatusAndDriverprofile_User_PhoneNumber("DELIVERED",phonenumber); // kiếm theo trạng thái đã giao
        return orders.stream().map(order -> cenvertOrder(order)).toList();
    }


     //hàm thay đổi status khi taif xế nhận đơn hàng
    @Transactional //transaction để khoá chéo khi mà thay đổi traạng thái
    public OrderResponseDTO assignDriver(Long orderId){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication(); //lấy phần nội dung của auth, đã lưu ở phần security
        String phonenumber = authentication.getName(); // ấy Phonenumber của driver
        //System.out.println("Tên của thằng driver là:"+authentication.getName());
        System.out.println("Authentication name: " + authentication.getName());
        System.out.println("Principal: " + authentication.getPrincipal());
        DriverProfile driverProfile = driverRepository.findByUser_PhoneNumber(phonenumber).orElseThrow(() -> new RuntimeException("Không tìm thấy driver bằng số điện thoại"));// lấy thông tin của driver đó
        //System.out.println("Thông tin của thằng driver là:"+driverProfile);
        Order order = orderRepository.findById(orderId).orElseThrow(()-> new RuntimeException("Không tìm thấy đơn hàng"));
        if(order.getDriverprofile() != null || !order.getStatus().equals("PENDING")) {
            throw new RuntimeException("Đơn hàng đã có tài xế ");
        }
//        if(driverProfile.getLicensePlace() == null){
//            throw  new RuntimeException("Tài xế chưa có giấy phép lái xe");
//        }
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
        String phonenumber = authentication.getName();// lấy  Phonenumber
        DriverProfile driverProfile = driverRepository.findByUser_PhoneNumber(phonenumber).orElseThrow(() -> new RuntimeException("Không tìm thấy driver bằng username"));
        // kiểm tra xem đơn hàng có phải của tài xế hay không
        if(order.getDriverprofile() == null || !order.getDriverprofile().getDriveid().equals(driverProfile.getDriveid())){
            throw new RuntimeException("Đơn hàng không thuộc về tài xế này");
        }

        //kiểm tra đơn hàng xem có đúng trạng thái asign không
        if(!order.getStatus().equals("ASSIGNED")){
            throw new RuntimeException("Đơn hàng không ở trạng thái đã nhận");
        }

        order.setStatus("ARRIVED_PICKUP");
        order.setArrivedPickupAt(LocalDateTime.now());
        Order orderdto = orderRepository.save(order);
        return cenvertOrder(orderdto);
    }

    // hàm thay đổi tuwf arrvied_pickup sang picked_up
    @Transactional
    public OrderResponseDTO changestatusArrived_pickedup(Long orderId){
        Order order = orderRepository.findById(orderId).orElseThrow(()-> new RuntimeException("Không tìm thấy đơn hàng"));
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication(); // lấy phần thông tin ở trogn security
        String phonenumber = authentication.getName();// lấy  Phonenumber
        DriverProfile driverProfile = driverRepository.findByUser_PhoneNumber(phonenumber).orElseThrow(() -> new RuntimeException("Không tìm thấy driver bằng username"));
        // kiểm tra xem đơn hàng có phải của tài xế hay không
        if(order.getDriverprofile() == null || !order.getDriverprofile().getDriveid().equals(driverProfile.getDriveid())){
            throw new RuntimeException("Đơn hàng không thuộc về tài xế này");
        }

        //kiểm tra đơn hàng xem có đúng trạng thái asign không
        if(!order.getStatus().equals("ARRIVED_PICKUP")){
            throw new RuntimeException("Đơn hàng không ở trạng thái đã đến");
        }

        order.setStatus("PICKED_UP");
        order.setPickedUpAt(LocalDateTime.now());
        Order orderdto = orderRepository.save(order);
        return cenvertOrder(orderdto);
    }

    // hàm thay đổi tuwf  picked_up sang ARRIVED_DELIVERY
    @Transactional
    public OrderResponseDTO changestatusArrived_delivery(Long orderId){
        Order order = orderRepository.findById(orderId).orElseThrow(()-> new RuntimeException("Không tìm thấy đơn hàng"));
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication(); // lấy phần thông tin ở trogn security
        String phonenumber = authentication.getName();// lấy  Phonenumber
        DriverProfile driverProfile = driverRepository.findByUser_PhoneNumber(phonenumber).orElseThrow(() -> new RuntimeException("Không tìm thấy driver bằng username"));
        // kiểm tra xem đơn hàng có phải của tài xế hay không
        if(order.getDriverprofile() == null || !order.getDriverprofile().getDriveid().equals(driverProfile.getDriveid())){
            throw new RuntimeException("Đơn hàng không thuộc về tài xế này");
        }

        //kiểm tra đơn hàng xem có đúng trạng thái asign không
        if(!order.getStatus().equals("PICKED_UP")){
            throw new RuntimeException("Đơn hàng không ở trạng thái đã lấy");
        }

        order.setStatus("ARRIVED_DELIVERY");
        order.setArrivedDeliveryAt(LocalDateTime.now());
        Order orderdto = orderRepository.save(order);
        return cenvertOrder(orderdto);
    }
    // hàm thay đổi tuwf  picked_up sang ARRIVED_DELIVERY
    @Transactional
    public OrderResponseDTO changestatusdelivered(Long orderId){
        Order order = orderRepository.findById(orderId).orElseThrow(()-> new RuntimeException("Không tìm thấy đơn hàng"));
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication(); // lấy phần thông tin ở trogn security
        String phonenumber = authentication.getName();// lấy  Phonenumber
        DriverProfile driverProfile = driverRepository.findByUser_PhoneNumber(phonenumber).orElseThrow(() -> new RuntimeException("Không tìm thấy driver bằng username"));
        // kiểm tra xem đơn hàng có phải của tài xế hay không
        if(order.getDriverprofile() == null || !order.getDriverprofile().getDriveid().equals(driverProfile.getDriveid())){
            throw new RuntimeException("Đơn hàng không thuộc về tài xế này");
        }

        //kiểm tra đơn hàng xem có đúng trạng thái asign không
        if(!order.getStatus().equals("ARRIVED_DELIVERY")){
            throw new RuntimeException("Đơn hàng không ở trạng thái đã lấy");
        }
        if(!driverProfile.getStatus_work().equals("BUSY")){
            throw new RuntimeException("Driver không ở trạng thái làm việc ");
        }
        driverProfile.setStatus_work("AVAILABLE");
        order.setStatus("DELIVERED");
        order.setDeliveredAt(LocalDateTime.now());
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
                .sealNumber(order.getSealNumber())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .assignedAt(order.getAssignedAt())
                .arrivedPickupAt(order.getArrivedPickupAt())
                .pickedUpAt(order.getPickedUpAt())
                .arrivedDeliveryAt(order.getArrivedDeliveryAt())
                .deliveredAt(order.getDeliveredAt())
                .pickupDeadline(order.getPickupDeadline())
                .senderName(order.getSenderName())
                .senderPhone(order.getSenderPhone())
                .senderAddress(order.getSenderAddress())
                .note(order.getNote())
                .weight(order.getWeight())
                .imageUrl(order.getImageUrl())
                .payment(order.getPayment())
                .build();

        if(order.getDriverprofile() != null ){
            dto.setDriverName(order.getDriverprofile().getUser().getFullName());
            dto.setDriverPhone(order.getDriverprofile().getUser().getPhoneNumber());
            //dto.setDriverLicensePlate(order.getDriverprofile().getLicensePlace());
        }
        return dto;
    }
}
