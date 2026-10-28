package dangthanh.logistics_hub.controller;

// mình gọi class này là qun tiếp tân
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

import static com.cloudinary.AccessControlRule.AccessType.token;

@RestController
@RequestMapping("/api/auth")

public class AuthController {


    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser (@RequestBody LoginRequest loginRequest) {//ResponseEntity đại diện cho toàn bộ http respone trả về front end <?> bởi vì class này có thể trả về 1 json hoặc 1 String lỗi nên để ?
        JwtResponse response = authService.authenticateUser(loginRequest);
        return ResponseEntity.ok(response); // tra về cho ResponseEntity để spring trar về chp client
    }

    @PostMapping(value = "/register", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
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

}
