package dangthanh.logistics_hub.service;

import dangthanh.logistics_hub.dto.OrderResponseDTO;
import dangthanh.logistics_hub.dto.RateOrderRequest;
import dangthanh.logistics_hub.entity.DriverProfile;
import dangthanh.logistics_hub.entity.Order;
import dangthanh.logistics_hub.entity.User;
import dangthanh.logistics_hub.repository.DriverRepository;
import dangthanh.logistics_hub.repository.OrderRepository;
import dangthanh.logistics_hub.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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
    private final ApplicationEventPublisher events;

    public OrderService(OrderRepository orderRepository,
                        UserRepository userRepository,
                        DriverRepository driverRepository,
                        CloudinaryService cloudinaryService, ApplicationEventPublisher events) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.driverRepository = driverRepository;
        this.cloudinaryService = cloudinaryService;
        this.events = events;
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
    public List<OrderResponseDTO> getALLorder_dto() {

        Authentication authentication = SecurityContextHolder
                .getContext().getAuthentication();

        String phonenumber = authentication.getName();

        List<Order> orders = orderRepository
                .findAllByDriverprofile_User_PhoneNumber(phonenumber);

        return orders.stream()
                .map(order -> cenvertOrder(order))
                .toList();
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


    // ✏️ MỚI: lấy tất cả đơn của sender đang đăng nhập (dùng cho tab Đơn hàng / Lịch sử / Trang chủ của sender)
    public List<OrderResponseDTO> getSenderOrders(){
        // ✏️ MỚI: SecurityContextHolder = nơi Spring Security giữ thông tin người đang đăng nhập (JWT filter đã điền sẵn);
        //   getName() là SĐT của sender. Lấy SĐT từ token (không nhận từ client) nên sender không xem được đơn của người khác.
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String phonenumber = authentication.getName();
        // ✏️ MỚI: tên hàm repository do Spring Data JPA tự dịch thành câu SQL: tìm Order theo User.phoneNumber,
        //   OrderByCreatedAtDesc = sắp xếp theo ngày tạo giảm dần (đơn mới nhất lên đầu)
        List<Order> orders = orderRepository.findAllByUser_PhoneNumberOrderByCreatedAtDesc(phonenumber);
        // ✏️ MỚI: stream().map(...).toList() = duyệt từng Order, đổi sang DTO (chỉ chứa dữ liệu trả cho app) rồi gom lại thành List
        return orders.stream().map(order -> cenvertOrder(order)).toList();
    }

    // ✏️ MỚI: sender huỷ đơn của chính mình, chỉ cho huỷ khi chưa có tài xế nhận (PENDING)
    // ✏️ MỚI: @Transactional = cả hàm chạy trong 1 giao dịch DB: nếu ném lỗi giữa chừng thì mọi thay đổi bị hoàn tác (rollback)
    @Transactional
    public OrderResponseDTO cancelOrder(Long orderId){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String phonenumber = authentication.getName(); // SĐT người đang đăng nhập
        // ✏️ MỚI: findById trả về Optional (hộp có thể rỗng); orElseThrow = có đơn thì lấy, không có thì ném lỗi "không tìm thấy"
        Order order = orderRepository.findForUpdate(orderId).orElseThrow(()-> new RuntimeException("Không tìm thấy đơn hàng"));
        // ✏️ MỚI: BẢO MẬT – chỉ chủ đơn mới được huỷ. Nếu đơn không có chủ hoặc SĐT chủ đơn khác SĐT đang đăng nhập => từ chối
        //   (tránh sender A huỷ đơn của sender B bằng cách đoán orderId)
        if(order.getUser() == null || !phonenumber.equals(order.getUser().getPhoneNumber())){
            throw new RuntimeException("Đơn hàng không thuộc về bạn");
        }
        // ✏️ MỚI: chỉ huỷ được khi đơn còn PENDING (chờ nhận) VÀ chưa có tài xế; đã có tài xế nhận thì không được huỷ nữa.
        //   Viết "PENDING".equals(x) thay vì x.equals("PENDING") để khỏi bị NullPointerException khi x là null.
        if(!"PENDING".equals(order.getStatus()) || order.getDriverprofile() != null){
            throw new RuntimeException("Chỉ có thể huỷ đơn khi chưa có tài xế nhận");
        }
        order.setStatus("CANCELLED"); // đổi trạng thái sang đã huỷ (không xoá đơn khỏi DB để còn lưu lịch sử)
        return cenvertOrder(orderRepository.save(order)); // save = ghi xuống DB, rồi đổi sang DTO trả về cho app
    }

    // ✏️ MỚI: sender đánh giá tài xế (1-5 sao) cho đơn của mình đã DELIVERED, mỗi đơn chỉ 1 lần
    @Transactional
    public OrderResponseDTO rateOrder(Long orderId, RateOrderRequest request){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String phonenumber = authentication.getName(); // SĐT người đang đăng nhập (lấy từ JWT)
        Order order = orderRepository.findForUpdate(orderId).orElseThrow(()-> new RuntimeException("Không tìm thấy đơn hàng"));
        // ✏️ MỚI: BẢO MẬT – chỉ chủ đơn mới được đánh giá (giống cancelOrder)
        if(order.getUser() == null || !phonenumber.equals(order.getUser().getPhoneNumber())){
            throw new RuntimeException("Đơn hàng không thuộc về bạn");
        }
        // ✏️ MỚI: chỉ đánh giá khi đơn đã giao xong (DELIVERED) và có tài xế để đánh giá
        if(!"DELIVERED".equals(order.getStatus()) || order.getDriverprofile() == null){
            throw new RuntimeException("Chỉ có thể đánh giá đơn đã giao thành công");
        }
        // ✏️ MỚI: rating != null nghĩa là đã chấm rồi => mỗi đơn chỉ được đánh giá 1 lần (chống chấm lại để "bơm" điểm)
        if(order.getRating() != null){
            throw new RuntimeException("Bạn đã đánh giá đơn hàng này rồi");
        }
        // ✏️ MỚI: lấy số sao từ request (nếu request null thì coi như chưa nhập); toán tử ba ngôi "điều kiện ? a : b"
        Integer rating = request == null ? null : request.getRating();
        // ✏️ MỚI: validate – bắt buộc phải có số sao và nằm trong khoảng 1..5 (không tin dữ liệu client gửi lên)
        if(rating == null || rating < 1 || rating > 5){
            throw new RuntimeException("Số sao đánh giá phải từ 1 đến 5");
        }
        // ✏️ MỚI: nhận xét là tuỳ chọn: null thì giữ null, có thì trim (cắt khoảng trắng 2 đầu); tối đa 500 ký tự (khớp độ dài cột DB)
        String comment = request.getComment() == null ? null : request.getComment().trim();
        if(comment != null && comment.length() > 500){
            throw new RuntimeException("Nhận xét tối đa 500 ký tự");
        }
        order.setRating(rating);
        // ✏️ MỚI: nhận xét rỗng thì lưu null thay vì chuỗi rỗng
        order.setRatingComment(comment == null || comment.isEmpty() ? null : comment);
        order.setRatedAt(LocalDateTime.now()); // ghi lại thời điểm đánh giá
        return cenvertOrder(orderRepository.save(order));
    }

     //hàm thay đổi status khi taif xế nhận đơn hàng
    @Transactional //transaction để khoá chéo khi mà thay đổi traạng thái
    public OrderResponseDTO assignDriver(Long orderId){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication(); //lấy phần nội dung của auth, đã lưu ở phần security
        String phonenumber = authentication.getName(); // ấy Phonenumber của driver
        // ✏️ SỬA (đợt 3): đã xoá 2 dòng System.out.println in authentication.getName()/getPrincipal() - log debug lộ thông tin người dùng
        //System.out.println("Tên của thằng driver là:"+authentication.getName());
        DriverProfile driverProfile = driverRepository.findByUser_PhoneNumber(phonenumber).orElseThrow(() -> new RuntimeException("Không tìm thấy driver bằng số điện thoại"));// lấy thông tin của driver đó
        //System.out.println("Thông tin của thằng driver là:"+driverProfile);
        Order order = orderRepository.findForUpdate(orderId).orElseThrow(()-> new RuntimeException("Không tìm thấy đơn hàng"));
        if(order.getDriverprofile() != null || !order.getStatus().equals("PENDING")) {
            throw new RuntimeException("Đơn hàng đã có tài xế ");
        }
//        if(driverProfile.getLicensePlace() == null){
//            throw  new RuntimeException("Tài xế chưa có giấy phép lái xe");
//        }
        // ✏️ SỬA: so sánh "BUSY".equals(...) để không NullPointerException khi status_work null
        //   (cách cũ driverProfile.getStatus_work().equals("BUSY") sẽ sập nếu getStatus_work() trả về null,
        //   vì không thể gọi .equals trên null; đặt hằng số "BUSY" lên trước thì luôn an toàn)
        if("BUSY".equals(driverProfile.getStatus_work())){
            throw new RuntimeException("Tài xế đang bận giao đơn khác, không thể nhận đơn");
        }
        // ✏️ MỚI: tài xế đang tắt trực ca thì không được nhận đơn mới
        //   (OFFLINE do tài xế tự bật/tắt ở DriverService.updateWorkStatus; chặn ở server vì app có thể bị bỏ qua/gọi API trực tiếp)
        if("OFFLINE".equals(driverProfile.getStatus_work())){
            throw new RuntimeException("Bạn đang tắt trực ca, hãy bật trực ca ở Trang chủ để nhận đơn");
        }
        driverProfile.setStatus_work("BUSY");

        order.setDriverprofile(driverProfile);
        order.setAssignedAt(LocalDateTime.now()); // gán giờ dô
        order.setStatus("ASSIGNED");

        return saveDriverStep(order);
    }

    // hàm thay đổi trạng thái từ assign sang đã đến nơi lấy ARRIVED_PICKUP
    @Transactional
    public OrderResponseDTO changestatusArrived_pickingup(Long orderId){
        Order order = orderRepository.findForUpdate(orderId).orElseThrow(()-> new RuntimeException("Không tìm thấy đơn hàng"));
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
        return saveDriverStep(order);
    }

    // hàm thay đổi tuwf arrvied_pickup sang picked_up
    @Transactional
    public OrderResponseDTO changestatusArrived_pickedup(Long orderId){
        Order order = orderRepository.findForUpdate(orderId).orElseThrow(()-> new RuntimeException("Không tìm thấy đơn hàng"));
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
        return saveDriverStep(order);
    }

    // hàm thay đổi tuwf  picked_up sang ARRIVED_DELIVERY
    @Transactional
    public OrderResponseDTO changestatusArrived_delivery(Long orderId){
        Order order = orderRepository.findForUpdate(orderId).orElseThrow(()-> new RuntimeException("Không tìm thấy đơn hàng"));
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
        return saveDriverStep(order);
    }
    // hàm thay đổi tuwf  picked_up sang ARRIVED_DELIVERY
    @Transactional
    public OrderResponseDTO changestatusdelivered(Long orderId){
        Order order = orderRepository.findForUpdate(orderId).orElseThrow(()-> new RuntimeException("Không tìm thấy đơn hàng"));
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
        // ✏️ SỬA: dùng "BUSY".equals(...) thay cho getStatus_work().equals("BUSY") để không bị NullPointerException khi trạng thái là null
        if(!"BUSY".equals(driverProfile.getStatus_work())){ // ✏️ SỬA: tránh NullPointerException
            throw new RuntimeException("Driver không ở trạng thái làm việc ");
        }
        driverProfile.setStatus_work("AVAILABLE");
        order.setStatus("DELIVERED");
        order.setDeliveredAt(LocalDateTime.now());
        return saveDriverStep(order);
    }


    private OrderResponseDTO saveDriverStep(Order order) {
        Order saved = orderRepository.save(order);
        // Người nhận lấy từ đơn trong DB, không lấy từ dữ liệu điện thoại gửi lên.
        events.publishEvent(new OrderStepChanged(saved.getUser().getUser_Id(), saved.getOrderId(), saved.getStatus()));
        return cenvertOrder(saved);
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
                .containerTypes(order.getContainerTypes())
                // ✏️ MỚI: trả thêm thông tin đánh giá (số sao, nhận xét, giờ đánh giá) để app hiển thị; chưa đánh giá thì là null
                .rating(order.getRating())
                .ratingComment(order.getRatingComment())
                .ratedAt(order.getRatedAt())
                .build();

        if(order.getDriverprofile() != null ){
            dto.setDriverName(order.getDriverprofile().getUser().getFullName());
            dto.setDriverPhone(order.getDriverprofile().getUser().getPhoneNumber());
            //dto.setDriverLicensePlate(order.getDriverprofile().getLicensePlace());
        }
        return dto;
    }
}
