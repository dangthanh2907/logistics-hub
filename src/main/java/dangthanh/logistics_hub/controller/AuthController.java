package dangthanh.logistics_hub.controller;

// mình gọi class này là qun tiếp tân
import dangthanh.logistics_hub.dto.ForgotPasswordRequest;
import dangthanh.logistics_hub.dto.JwtResponse;
import dangthanh.logistics_hub.dto.LoginRequest;
import dangthanh.logistics_hub.dto.RegisterRequest;
import dangthanh.logistics_hub.entity.DriverProfile;
import dangthanh.logistics_hub.entity.Order;
import dangthanh.logistics_hub.entity.User;
import dangthanh.logistics_hub.repository.UserRepository;
import dangthanh.logistics_hub.security.JwtUtils;
import dangthanh.logistics_hub.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;


@RestController
@RequestMapping("/api/auth")

public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser (@RequestBody LoginRequest loginRequest) {//ResponseEntity đại diện cho toàn bộ http respone trả về front end <?> bởi vì class này có thể trả về 1 json hoặc 1 String lỗi nên để ?
        JwtResponse response = authService.authenticateUser(loginRequest);
        return ResponseEntity.ok(response); // tra về cho ResponseEntity để spring trar về chp client
    }

    @PostMapping(value = "/register")
    public ResponseEntity<?> registerUser(
            @RequestParam("form_register") String formRegisterJson, // Nhận chuỗi JSON chứa thông tin User/Driver
            @RequestParam(value = "licenseFront", required = false) MultipartFile licenseFront,
            @RequestParam(value = "licenseBack", required = false) MultipartFile licenseBack,
            @RequestParam(value = "vehicle_registrationFront", required = false) MultipartFile vehicleRegistrationFront,
            @RequestParam(value = "vehicle_registrationBack", required = false) MultipartFile vehicleRegistrationBack
    ) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            // Chuyển chuỗi JSON từ client thành RegisterRequest DTO chung
            RegisterRequest request = objectMapper.readValue(formRegisterJson, RegisterRequest.class);

            authService.registerUser(request, licenseFront, licenseBack, vehicleRegistrationFront, vehicleRegistrationBack);

            return ResponseEntity.ok("Đăng ký thành công tài khoản " + request.getRole() + "!");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Đăng ký thất bại: " + e.getMessage());
        }
    }

    // ✏️ MỚI: quên mật khẩu bước 1 – body {"phonenumber", "email"}; gửi mã 6 số về email nếu khớp tài khoản
    // - @PostMapping("/forgot-password"): hàm này xử lý request POST tới /api/auth/forgot-password.
    // - @RequestBody: Spring đọc JSON trong body của request rồi tự biến thành object ForgotPasswordRequest.
    // - Vì sao luôn trả CÙNG 1 câu thông báo dù SĐT/email đúng hay sai? Để kẻ xấu không dò được
    //   số điện thoại nào đã có tài khoản (bảo mật). Việc kiểm tra + gửi mail nằm trong AuthService.
    // - Map.of("message", "...") tạo nhanh 1 Map, Spring sẽ trả về JSON dạng {"message": "..."}.
    @PostMapping("/forgot-password")
    public ResponseEntity<Map<String, String>> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        authService.requestPasswordReset(request);
        return ResponseEntity.ok(Map.of("message",
                "Nếu số điện thoại và email khớp với tài khoản, mã xác nhận đã được gửi tới email của bạn."));
    }

    // ✏️ MỚI: quên mật khẩu bước 2 – body {"phonenumber", "code", "newPassword"}
    // Người dùng nhập mã 6 số nhận qua email + mật khẩu mới. Dùng lại ForgotPasswordRequest
    // (chỉ điền các trường cần thiết). Nếu mã sai/hết hạn, AuthService sẽ ném lỗi;
    // mã đúng thì mật khẩu được đổi và mã bị xoá khỏi DB.
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, String>> resetPassword(@RequestBody ForgotPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(Map.of("message", "Đặt lại mật khẩu thành công, vui lòng đăng nhập lại."));
    }

}
