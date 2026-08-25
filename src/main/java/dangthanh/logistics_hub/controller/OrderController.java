package dangthanh.logistics_hub.controller;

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
    private Order createOrder(@RequestBody Order order){
        return orderService.createOrder(order); //lấy orderservice ra có hàm create chứa repository làm việc với database
    }

    @GetMapping// đánh dấu ha get để lấy all order
    private List<Order> getAllorder (){
        return orderService.getALLorder();
    }


}
