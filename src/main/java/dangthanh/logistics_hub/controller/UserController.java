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

//    @PostMapping // đánh dấu hàm POST tạo dữ lệu
//    public User createUser(@RequestBody User user){ //@RequestBody để nói với springboot rằng là hãy lấy dữ liệu ở phn body request
//        return userService.create_user(user);
//    }

    @PutMapping("/{id}") // đánh dấu hàm PUT để cập nhật , {id} là chỗ trống để nhận ID từ URL.
    public User updateUser(@PathVariable Long id ,@RequestBody User user){ //PathVariable để chộp lấy id ở URL
        return userService.updateUser(id,user);
    }


    @PreAuthorize("hasRole('SENDER')")
    @GetMapping("/search")
    public UserResposeDTO searchuser(){
        return userService.searchUser();
    }

//    @PutMapping("/{id}/deactivate") // hàm vô hiệu hoá tài khoản
//    public User deactivateUser(@PathVariable Long id){
//        return userService.deactivateUser(id);
//    }
//
//    @PutMapping("/{id}/reactivate") // hàm kích loại lại tài khoản
//    public User reactivateUser( @PathVariable Long id){
//        return userService.reactivateUser(id);
//    }
//    // hàm Tìm kiếm user
//    @GetMapping("/search")
//    public List<User> searchUser (@RequestParam(value = "keyword", required = false) String keyword){ //@RequestParam để lấy các ký tự ở phía sau URL
//        return userService.searchUser(keyword);
//    }

}
