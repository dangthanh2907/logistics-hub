package dangthanh.logistics_hub.controller;


import dangthanh.logistics_hub.dto.ChangePasswordRequest;
import dangthanh.logistics_hub.dto.UpdateProfileRequest;
import dangthanh.logistics_hub.dto.UserResponseDTO_Driver;
import dangthanh.logistics_hub.dto.UserResponseDTO_Sender;
import dangthanh.logistics_hub.entity.User;
import dangthanh.logistics_hub.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController // Báo cho Spring Boot biết đây là trạm tiếp nhận API trả về JSON
@RequestMapping("/api/users") // Địa chỉ gốc để gọi vào trạm này
@CrossOrigin(origins = "*") // Nới lỏng bảo mật để sau này React gọi sang không bị chặn
public class UserController {
    @Autowired // tự tạo một đối tượng , bởi vì cái cần dùng là interface nên không thể new object nên aitowire sẽ giúp tạo một lớp implemen để có thể chấm phương thức
    private UserService userService; // gọi service để xử lý nghiệp vụ


    // ✏️ SỬA: trước đây mọi user đã đăng nhập đều xem được toàn bộ danh sách user => chỉ ADMIN
    // @PreAuthorize("hasRole('ADMIN')") = "chỉ ai có vai trò ADMIN mới được vào hàm này", người khác nhận lỗi 403.
    // Lý do sửa: danh sách user chứa thông tin cá nhân, không nên cho sender/driver xem của người khác.
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping //hàm GET để lấy dữ liệu
    public List<User> getAlluser(){
        return userService.getAlluser(); // laasy user từ service
    }

    // ✏️ SỬA: giờ chỉ DRIVER gọi được và trả về UserResponseDTO_Driver (DTO = object chỉ chứa các trường cần gửi cho app,
    // khác entity User là object ánh xạ bảng DB, có cả dữ liệu nhạy cảm như passwordHash). Hồ sơ trả về là của chính người đăng nhập.
    @PreAuthorize("hasRole('DRIVER')")
    @GetMapping("/search")
    public UserResponseDTO_Driver searchUser(){
        return userService.searchUser_driver();
    }


    // ✏️ MỚI: tương tự /search nhưng dành cho SENDER, trả về UserResponseDTO_Sender (không có thông tin xe)
    @PreAuthorize("hasRole('SENDER')")
    @GetMapping("/search_sender")
    public UserResponseDTO_Sender searchuser_sender(){
        return userService.searchUser_sender();
    }

    // ✏️ MỚI: sender/driver tự cập nhật họ tên, email, địa chỉ (driver thêm loại xe, biển số)
    // - hasAnyRole('SENDER','DRIVER'): cho phép 1 trong 2 vai trò. "me" nghĩa là chính người đang đăng nhập (lấy từ token).
    // - Kiểu trả về Object vì sender nhận UserResponseDTO_Sender còn driver nhận UserResponseDTO_Driver.
    // - Trường nào trong UpdateProfileRequest là null thì giữ nguyên giá trị cũ.
    @PreAuthorize("hasAnyRole('SENDER','DRIVER')")
    @PutMapping("/me")
    public Object updateMe(@RequestBody UpdateProfileRequest request){
        return userService.updateMe(request);
    }

    // ✏️ MỚI: đổi mật khẩu khi đã đăng nhập
    // isAuthenticated(): chỉ cần đã đăng nhập (mọi vai trò). Service kiểm tra mật khẩu cũ đúng,
    // mật khẩu mới khác cũ và đủ mạnh; mật khẩu luôn được mã hoá (hash) trước khi lưu.
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/me/password")
    public ResponseEntity<Map<String, String>> changePassword(@RequestBody ChangePasswordRequest request){
        userService.changePassword(request);
        return ResponseEntity.ok(Map.of("message", "Đổi mật khẩu thành công"));
    }

}
