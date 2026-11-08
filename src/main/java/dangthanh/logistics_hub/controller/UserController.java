package dangthanh.logistics_hub.controller;

import dangthanh.logistics_hub.dto.UserResposeDTO;
import dangthanh.logistics_hub.entity.User;
import dangthanh.logistics_hub.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // Báo cho Spring Boot biết đây là trạm tiếp nhận API trả về JSON
@RequestMapping("/api/users") // Địa chỉ gốc để gọi vào trạm này
@CrossOrigin(origins = "*") // Nới lỏng bảo mật để sau này React gọi sang không bị chặn
public class UserController {
    @Autowired // tự tạo một đối tượng , bởi vì cái cần dùng là interface nên không thể new object nên aitowire sẽ giúp tạo một lớp implemen để có thể chấm phương thức
    private UserService userService; // gọi service để xử lý nghiệp vụ


    @GetMapping //hàm GET để lấy dữ liệu
    public List<User> getAlluser(){
        return userService.getAlluser(); // laasy user từ service
    }


    @GetMapping("/search")
    public UserResposeDTO searchuser(){
        return userService.searchUser();
    }


}
