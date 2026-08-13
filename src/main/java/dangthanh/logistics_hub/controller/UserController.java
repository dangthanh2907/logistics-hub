package dangthanh.logistics_hub.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController // Báo cho Spring Boot biết đây là trạm tiếp nhận API trả về JSON
@RequestMapping("/api/users") // Địa chỉ gốc để gọi vào trạm này
@CrossOrigin(origins = "*") // Nới lỏng bảo mật để sau này React gọi sang không bị chặn
public class UserController {

    }
}
