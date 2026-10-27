package dangthanh.logistics_hub.controller;

import dangthanh.logistics_hub.dto.OrderResponseDTO;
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
    private UserRepository userRepository;

    //hàm tạo mới order
    @PreAuthorize("hasRole('SENDER')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE) // đánh dấu hàm post để toạ 1 đối tượng  , MULTIPART_FORM_DATA_VALUE định dạng request chp chép gửi nhiều phần từ  gồm ảnh và json
    public Order createOrder(@RequestParam("order") String orderJson , @RequestParam("image")MultipartFile image ){ // lấy phần order và image ở requets và đưa vào biến ở dạng String và MultipartFile
        ObjectMapper objectMapper = new ObjectMapper(); // ObjectMapper là 1 class giúp chuyển đổi từ dạng json sang object để java hiểu
        Order order = objectMapper.readValue(orderJson, Order.class); // readvalue dùng để chuyển dạng json sang object, còn convertvalue là dùng để chuyển từ kiểu dữ liệu này sang object ví dụ map có key, value -> object
        return orderService.createOrder(order,image);
    }

    @PreAuthorize("hasRole('DRIVER')")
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


}
