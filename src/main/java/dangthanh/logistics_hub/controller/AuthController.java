package dangthanh.logistics_hub.controller;

// mình gọi class này là qun tiếp tân
import dangthanh.logistics_hub.dto.JwtResponse;
import dangthanh.logistics_hub.dto.LoginRequest;
import dangthanh.logistics_hub.dto.RegisterRequest;
import dangthanh.logistics_hub.entity.User;
import dangthanh.logistics_hub.repository.UserRepository;
import dangthanh.logistics_hub.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @Autowired
    private   UserRepository  userRepository;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> authenticateUser (@RequestBody LoginRequest loginRequest) {//ResponseEntity đại diện cho toàn bộ http respone trả về front end <?> bởi vì class này có thể trả về 1 json hoặc 1 String lỗi nên để ?

        User user = userRepository.findByUsername(loginRequest.getUsername()).orElseThrow(()-> new RuntimeException("Không tìm thấy tài khoản"));// vì optinal trả về 2 trường hợp nên phải có orElse để khi optinal trống thì nép lỗi còn khi có user thì gắn vào user
        if(!passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash())){
            throw new RuntimeException("Mật khẩu không chính xác");
        }
        String token = jwtUtils.genarateJwtToken(user.getUsername(), user.getRole()); // tạo JWT cho username
        return ResponseEntity.ok(new JwtResponse(token,user.getRole())); // tra về cho ResponseEntity để spring trar về chp client
    }

    @PostMapping("/register")
    public  ResponseEntity<?> registerUser(@RequestBody RegisterRequest registerRequest){
        if(userRepository.findByUsername(registerRequest.getUsername()).isPresent()){
            return ResponseEntity.badRequest().body("Username đã tồn tại!");
        }

        String userRole = registerRequest.getRole().toUpperCase();
        if(!userRole.equals("SENDER") && !userRole.equals("DRIVER") ){
            return ResponseEntity.badRequest().body("Quyền không hợp lệ!");
        }

        String encode = passwordEncoder.encode(registerRequest.getPassword());
        //tạo mới 1 user để gán thông tin vào
        User user = User.builder()
                .username(registerRequest.getUsername())
                .role(registerRequest.getRole())
                .passwordHash(encode)
                .build();
        userRepository.save(user);

        return ResponseEntity.ok("Đăng ký thành công tài khoản " + userRole + "!");

    }

}
