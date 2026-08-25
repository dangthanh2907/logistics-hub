package dangthanh.logistics_hub.service;

import dangthanh.logistics_hub.entity.Order;
import dangthanh.logistics_hub.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderService {
    @Autowired
    //gọi repository để làm việc với database
    private OrderRepository orderRepository;
    // hàm tạo order
    public Order createOrder (Order order){
        return orderRepository.save(order); // lưu order
    }


    //hàm lấy các order
    public List<Order> getALLorder (){
        return orderRepository.findAll();
    }
}
