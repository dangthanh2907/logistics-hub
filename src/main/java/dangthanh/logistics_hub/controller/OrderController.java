package dangthanh.logistics_hub.controller;

import dangthanh.logistics_hub.dto.OrderResponseDTO;
import dangthanh.logistics_hub.dto.RateOrderRequest;
import dangthanh.logistics_hub.entity.Order;
import dangthanh.logistics_hub.entity.User;
import dangthanh.logistics_hub.repository.UserRepository;
import dangthanh.logistics_hub.service.OrderService;
import dangthanh.logistics_hub.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {
    @Autowired
    private OrderService orderService;

    //hàm tạo mới order
    @PreAuthorize("hasRole('SENDER')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE) // đánh dấu hàm post để toạ 1 đối tượng  , MULTIPART_FORM_DATA_VALUE định dạng request chp chép gửi nhiều phần từ  gồm ảnh và json
    // ✏️ SỬA: image required = false vì app cho phép ảnh "Tùy chọn"; trước đây không gửi ảnh sẽ bị 400 (OrderService đã có sẵn kiểm tra image != null)
    // Giải thích: @RequestParam lấy 1 phần của request theo tên ("order" hoặc "image").
    // Mặc định tham số bắt buộc (required = true) => thiếu là Spring báo lỗi 400 Bad Request.
    // Đặt required = false thì thiếu ảnh vẫn được, biến image sẽ là null.
    public Order createOrder(@RequestParam("order") String orderJson , @RequestParam(value = "image", required = false) MultipartFile image ){ // lấy phần order và image ở requets và đưa vào biến ở dạng String và MultipartFile
        ObjectMapper objectMapper = new ObjectMapper(); // ObjectMapper là 1 class giúp chuyển đổi từ dạng json sang object để java hiểu
        Order order = objectMapper.readValue(orderJson, Order.class); // readvalue dùng để chuyển dạng json sang object, còn convertvalue là dùng để chuyển từ kiểu dữ liệu này sang object ví dụ map có key, value -> object
        return orderService.createOrder(order,image);
    }

    // ✏️ SỬA: trước đây là hasRole('DRIVER'); nay chỉ ADMIN được xem TẤT CẢ đơn hàng (tài xế đã có /available và /driver riêng)
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping// đánh dấu hàm get để lấy all order
    public List<Order> getAllorder (){
        return orderService.getALLorder();
    }

    @PreAuthorize("hasRole('DRIVER')")
    @GetMapping("/driver") //hàm lấy các order theo id_driver
    public List<OrderResponseDTO> getAllorderIddriver(){
        return orderService.getALLorder_dto();
    }


    //hàm get lấy các order đang chưa có driver nhận
    @PreAuthorize("hasRole('DRIVER')") // kiểm tra xem người dùng cso role là driver không
    @GetMapping("/available")
    public List<OrderResponseDTO> getavailableOrder(){
        return orderService.getavailableOrder();
    }


    //hàm put để cập nhật trạng thái đơn hàng từ pending thành assign và gán thông tin driver vào
    @PreAuthorize("hasRole('DRIVER')")
    @PutMapping("/{orderId}/assign")
    public OrderResponseDTO changeAssignOrder(@PathVariable Long orderId ){
        return orderService.assignDriver(orderId);
    }

    @PreAuthorize("hasRole('DRIVER')")
    @PutMapping("/{orderId}/arrived_pickingup")
    public  OrderResponseDTO changearrived_pickingupOrder(@PathVariable Long orderId){
        return orderService.changestatusArrived_pickingup(orderId);
    }

    @PreAuthorize("hasRole('DRIVER')")
    @PutMapping("/{orderId}/picked_up")
    public  OrderResponseDTO changearrived_pickedupOrder(@PathVariable Long orderId){
        return orderService.changestatusArrived_pickedup(orderId);
    }

    @PreAuthorize("hasRole('DRIVER')")
    @PutMapping("/{orderId}/arrived_delivery")
    public  OrderResponseDTO changearrived_arriveddelivery(@PathVariable Long orderId){
        return orderService.changestatusArrived_delivery(orderId);
    }

    @PreAuthorize("hasRole('DRIVER')")
    @PutMapping("/{orderId}/delivered")
    public  OrderResponseDTO changearrived_delivered(@PathVariable Long orderId){
        return orderService.changestatusdelivered(orderId);
    }


    @PreAuthorize("hasRole('DRIVER')")
    @GetMapping("/driver/finish") //hàm lấy các order theo id_driver
    public List<OrderResponseDTO> getorderfinish(){
        return orderService.getorderfinis();
    }

    // ✏️ MỚI: danh sách đơn của sender đang đăng nhập
    // Sender chưa có API xem đơn của mình nên app không làm được tab "Đơn hàng"/"Lịch sử".
    // Không cần truyền id: service lấy số điện thoại từ token JWT của người đang đăng nhập rồi lọc đơn
    // (mới nhất lên đầu). Trả về OrderResponseDTO (chỉ các trường cần thiết) thay vì trả thẳng entity Order.
    @PreAuthorize("hasRole('SENDER')")
    @GetMapping("/sender")
    public List<OrderResponseDTO> getSenderOrders(){
        return orderService.getSenderOrders();
    }

    // ✏️ MỚI: sender huỷ đơn đang chờ nhận
    // @PathVariable Long orderId: lấy giá trị nằm trong đường dẫn, chỗ {orderId}
    // (ví dụ PUT /api/orders/15/cancel => orderId = 15).
    // Quy tắc (kiểm tra trong OrderService): chỉ huỷ được đơn CỦA MÌNH, còn PENDING và chưa có tài xế; sau đó status = CANCELLED.
    @PreAuthorize("hasRole('SENDER')")
    @PutMapping("/{orderId}/cancel")
    public OrderResponseDTO cancelOrder(@PathVariable Long orderId){
        return orderService.cancelOrder(orderId);
    }

    // ✏️ MỚI: sender đánh giá tài xế sau khi đơn đã giao, body {"rating": 1..5, "comment": "..."}
    // Kết hợp 2 nguồn dữ liệu: orderId lấy từ URL (@PathVariable), rating/comment lấy từ JSON body (@RequestBody -> RateOrderRequest).
    // Quy tắc (trong OrderService): đơn phải của mình, đã DELIVERED, và mỗi đơn chỉ đánh giá 1 lần.
    @PreAuthorize("hasRole('SENDER')")
    @PutMapping("/{orderId}/rate")
    public OrderResponseDTO rateOrder(@PathVariable Long orderId, @RequestBody RateOrderRequest request){
        return orderService.rateOrder(orderId, request);
    }


}
