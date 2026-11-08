package dangthanh.logistics_hub.service;
import dangthanh.logistics_hub.dto.JwtResponse;
import dangthanh.logistics_hub.dto.LoginRequest;
import dangthanh.logistics_hub.dto.RegisterRequest;
import dangthanh.logistics_hub.entity.DriverProfile;
import dangthanh.logistics_hub.entity.User;
import dangthanh.logistics_hub.repository.DriverRepository;
import dangthanh.logistics_hub.repository.UserRepository;
import dangthanh.logistics_hub.security.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private CloudinaryService cloudinaryService;


    // hàm dng nhập
    public JwtResponse authenticateUser(LoginRequest loginRequest){
        User user = userRepository.findByPhoneNumber(loginRequest.getPhonenumber()).orElseThrow(()-> new RuntimeException("Không tìm thấy tài khoản"));// vì optinal trả về 2 trường hợp nên phải có orElse để khi optinal trống thì nép lỗi còn khi có user thì gắn vào user
        if(!passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash())){
            throw new RuntimeException("Mật khẩu không chính xác");
        }
        String token = jwtUtils.genarateJwtToken(user.getPhoneNumber(), user.getRole()); // tạo JWT
        return new JwtResponse(token, user.getRole());
    }



    //hàm xử lý đăng ký
    public User registerUser(RegisterRequest request,
                             MultipartFile licenseFront,
                             MultipartFile licenseBack,
                             MultipartFile vehicleRegistrationFront,
                             MultipartFile vehicleRegistrationBack) {

        if (userRepository.findByPhoneNumber(request.getPhonenumber()).isPresent()) {
            throw new RuntimeException("Số điện thoại này đã được đăng ký!");
        }

        String role = request.getRole().toUpperCase();
        if (!role.equals("SENDER") && !role.equals("DRIVER")) {
            throw new RuntimeException("Quyền (role) không hợp lệ!");
        }

        String encodePassword = passwordEncoder.encode(request.getPassword());
        String status = role.equals("DRIVER") ? "PENDING" : "ACTIVE";
        User user = User.builder()
                .fullName(request.getFullname())
                .phoneNumber(request.getPhonenumber())
                .passwordHash(encodePassword)
                .email(request.getEmail())
                .role(role)
                .status(status)
                .build();

        User savedUser = userRepository.save(user);

        // 3. Nếu role là DRIVER thì tiến hành upload ảnh và lưu vào DriverProfile
        if (role.equals("DRIVER")) {
            // Kiểm tra xem tài xế đã truyền đủ ảnh chưa
            if (licenseFront == null || licenseBack == null || vehicleRegistrationFront == null || vehicleRegistrationBack == null) {
                throw new RuntimeException("Tài xe phải cung cấp đầy đủ 4 ảnh bằng lái và giấy tờ xe!");
            }

            // Upload ảnh lên Cloudinary
            String licenseFrontUrl = cloudinaryService.uploadFile(licenseFront);
            String licenseBackUrl = cloudinaryService.uploadFile(licenseBack);
            String vehicleRegFrontUrl = cloudinaryService.uploadFile(vehicleRegistrationFront);
            String vehicleRegBackUrl = cloudinaryService.uploadFile(vehicleRegistrationBack);


            // Tạo và lưu DriverProfile
            DriverProfile driverProfile = DriverProfile.builder()
                    .user(savedUser) // Gắn khóa ngoại trỏ tới User vừa tạo
                    .licenseFrontUrl(licenseFrontUrl)
                    .licenseBackUrl(licenseBackUrl)
                    .vehicle_registrationFrontUrl(vehicleRegFrontUrl)
                    .vehicle_registrationBackUrl(vehicleRegBackUrl)
                    .vehicle_number(request.getVehicle_number())
                    .vehicle_type(request.getVehicle_type())
                    .status_work("OFFLINE")
                    .build();

            driverRepository.save(driverProfile);
        }

        return savedUser;

    }






    // Kiểm tra xem số điện thoại đã tồn tại trong database chưa
//        if (userRepository.findByPhoneNumber(registerRequest.getPhonenumber()).isPresent()) {
//        throw new RuntimeException("Số điện thoại này đã được đăng ký!");
//    }
//
//    String userRole = registerRequest.getRole().toUpperCase();
//        if(!userRole.equals("SENDER") && !userRole.equals("DRIVER")){
//        throw new RuntimeException("Quyền không hợp lệ!");
//    }
//
//    String encodedPassword = passwordEncoder.encode(registerRequest.getPassword());// băm mật khẩu
//
//    // 1. Tạo mới và lưu thông tin User trước để có ID (User ID) làm khóa ngoại
//    User user = User.builder()
//            .phoneNumber(registerRequest.getPhonenumber())
//            .fullName(registerRequest.getFullname())
//            .role(userRole)
//            .passwordHash(encodedPassword)
//            .build();
//
//    User savedUser = userRepository.save(user);
//
//        if(userRole.equals("DRIVER")) {
//        DriverProfile driverProfile = DriverProfile.builder()
//                .user(savedUser)
//                .status_work("AVAILABLE")
//                .build();
//
//        driverRepository.save(driverProfile);
//    }
//
//        return savedUser;
}
