package dangthanh.logistics_hub.controller;

import dangthanh.logistics_hub.dto.OrderResponseDTO;
import dangthanh.logistics_hub.entity.Order;
import dangthanh.logistics_hub.service.OrderService;
import dangthanh.logistics_hub.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {
    @Autowired
    private OrderService orderService;

    //hàm tạo mới order
    @PostMapping // đánh dấu hàm post để thêm 1 đối tượng
    public Order createOrder(@RequestBody Order order){
        return orderService.createOrder(order); //lấy orderservice ra có hàm create chứa repository làm việc với database
    }

    @GetMapping// đánh dấu hàm get để lấy all order
    public List<Order> getAllorder (){
        return orderService.getALLorder();
    }

    @GetMapping("/driver/{driver_Id}") //hàm lấy các order theo id_driver
    public List<OrderResponseDTO> getAllorderIddriver(@PathVariable Long driver_Id){
        return orderService.getALLorder_dto(driver_Id);
    }


    //hàm get lấy các order đang chưa có driver nhận
    @GetMapping("/available")
    public List<OrderResponseDTO> getavailableOrder(){
        return orderService.getavailableOrder();
    }
    //hàm put để cập nhật trạng thái đơn hàng từ pending thành assign và gán thông tin driver vào
    @PutMapping("/{orderId}/assign/{driverId}")
    public OrderResponseDTO changeAssignOrder(@PathVariable Long orderId, @PathVariable Long driverId){
        return orderService.assignDriver(orderId,driverId);
    }

}
