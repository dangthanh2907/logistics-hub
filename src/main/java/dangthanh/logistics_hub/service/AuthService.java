package dangthanh.logistics_hub.service;
import dangthanh.logistics_hub.dto.ForgotPasswordRequest;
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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Optional;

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

    @Autowired
    private EmailService emailService;


    // hàm dng nhập
    public JwtResponse authenticateUser(LoginRequest loginRequest){
        User user = userRepository.findByPhoneNumber(loginRequest.getPhonenumber()).orElseThrow(()-> new RuntimeException("Không tìm thấy tài khoản"));// vì optinal trả về 2 trường hợp nên phải có orElse để khi optinal trống thì nép lỗi còn khi có user thì gắn vào user
        if(!passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash())){
            throw new RuntimeException("Mật khẩu không chính xác");
        }
        String token = jwtUtils.genarateJwtToken(user.getPhoneNumber(), user.getRole()); // tạo JWT
        return new JwtResponse(token, user.getRole());
    }



    // ✏️ MỚI: QUÊN MẬT KHẨU – bước 1: nhập SĐT + email đã đăng ký => gửi mã 6 số về email.
    // Luôn trả cùng 1 thông báo dù SĐT/email có khớp hay không để không lộ tài khoản nào tồn tại.
    // Chỉ lưu hash của mã (giống mật khẩu), mã hết hạn sau RESET_CODE_MINUTES phút, tối đa RESET_MAX_ATTEMPTS lần nhập sai.
    // ✏️ MỚI: các hằng số cấu hình (static final = giá trị cố định, không đổi khi chạy):
    //   - mã sống 10 phút, sai tối đa 5 lần, phải chờ 60 giây mới được xin mã mới.
    private static final int RESET_CODE_MINUTES = 10;
    private static final int RESET_MAX_ATTEMPTS = 5;
    private static final int RESET_RESEND_SECONDS = 60;
    // ✏️ MỚI: SecureRandom = bộ sinh số ngẫu nhiên "an toàn" dùng cho bảo mật (khó đoán hơn Random thường).
    //   Tạo 1 lần dùng chung cho cả class vì tạo mới mỗi lần sẽ tốn tài nguyên.
    private static final SecureRandom RANDOM = new SecureRandom();

    // ✏️ MỚI: @Transactional = gói cả hàm trong 1 "giao dịch" database: các lệnh save bên trong
    //   hoặc cùng thành công, hoặc nếu có lỗi (exception) thì hoàn tác hết, tránh dữ liệu lưu dở dang.
    @Transactional
    public void requestPasswordReset(ForgotPasswordRequest request){
        // ✏️ MỚI: kiểm tra đầu vào – thiếu SĐT hoặc email thì báo lỗi ngay (isBlank = null hoặc chỉ toàn khoảng trắng)
        if(request == null || isBlank(request.getPhonenumber()) || isBlank(request.getEmail())){
            throw new RuntimeException("Vui lòng nhập số điện thoại và email đã đăng ký");
        }
        // ✏️ MỚI: Optional là "chiếc hộp" có thể chứa user hoặc rỗng (không tìm thấy) – tránh NullPointerException.
        //   trim() cắt khoảng trắng thừa hai đầu.
        Optional<User> found = userRepository.findByPhoneNumber(request.getPhonenumber().trim());
        // ✏️ MỚI: BẢO MẬT – nếu không có user, user chưa có email, hoặc email không khớp (so sánh không phân biệt hoa/thường)
        //   thì chỉ return im lặng (không báo lỗi, không gửi mail). Nhờ vậy kẻ xấu không dò được SĐT nào đã đăng ký.
        if(found.isEmpty() || found.get().getEmail() == null
                || !found.get().getEmail().trim().equalsIgnoreCase(request.getEmail().trim())){
            return;
        }
        User user = found.get();
        LocalDateTime now = LocalDateTime.now(); // thời điểm hiện tại, dùng để tính hạn của mã
        // chống spam: mã cũ mới gửi chưa đủ RESET_RESEND_SECONDS giây thì không gửi lại
        // ✏️ MỚI: ta không lưu "giờ gửi", nên suy ra: giờ gửi = hạn - 10 phút. Nếu giờ gửi + 60 giây vẫn còn ở tương lai
        //   (isAfter(now)) nghĩa là mới gửi chưa đến 60 giây => chặn.
        if(user.getResetCodeExpiry() != null
                && user.getResetCodeExpiry().minusMinutes(RESET_CODE_MINUTES).plusSeconds(RESET_RESEND_SECONDS).isAfter(now)){
            throw new RuntimeException("Vui lòng đợi " + RESET_RESEND_SECONDS + " giây trước khi yêu cầu mã mới");
        }
        // ✏️ MỚI: sinh số ngẫu nhiên 0..999999 rồi định dạng "%06d" = luôn đủ 6 chữ số (thêm số 0 ở đầu, vd 000123)
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        // ✏️ MỚI: BẢO MẬT – chỉ lưu HASH (băm một chiều, bằng BCrypt) của mã, không lưu mã gốc.
        //   BCrypt là thuật toán băm: từ hash không thể suy ngược ra mã, nên lỡ lộ database cũng không lộ mã.
        user.setResetCodeHash(passwordEncoder.encode(code));
        user.setResetCodeExpiry(now.plusMinutes(RESET_CODE_MINUTES)); // hạn dùng = bây giờ + 10 phút
        user.setResetAttempts(0); // mã mới thì đếm lại số lần nhập sai từ 0
        userRepository.save(user); // lưu xuống database
        // ✏️ MỚI: gửi mã GỐC (chưa băm) cho người dùng qua email; chỉ email mới biết mã này
        emailService.sendResetCode(user.getEmail(), user.getFullName(), code, RESET_CODE_MINUTES);
    }

    // ✏️ MỚI: QUÊN MẬT KHẨU – bước 2: nhập mã + mật khẩu mới
    // ✏️ MỚI: mặc định @Transactional sẽ HOÀN TÁC (rollback) mọi thay đổi khi hàm ném RuntimeException.
    //   Ở đây ta cần ngược lại: khi nhập sai mã, ta vẫn phải LƯU số lần sai (resetAttempts + 1) rồi mới ném lỗi,
    //   nên dùng noRollbackFor = RuntimeException.class để không bị hoàn tác.
    @Transactional(noRollbackFor = RuntimeException.class) // vẫn lưu số lần nhập sai khi ném lỗi
    public void resetPassword(ForgotPasswordRequest request){
        // ✏️ MỚI: kiểm tra đủ dữ liệu: SĐT, mã, mật khẩu mới
        if(request == null || isBlank(request.getPhonenumber()) || isBlank(request.getCode()) || request.getNewPassword() == null){
            throw new RuntimeException("Vui lòng nhập đầy đủ mã xác nhận và mật khẩu mới");
        }
        // ✏️ MỚI: orElseThrow = nếu Optional rỗng (không có user) thì ném lỗi; nếu có thì lấy user ra.
        //   Thông báo lỗi cố ý giống các lỗi mã bên dưới để không lộ SĐT có tồn tại hay không.
        User user = userRepository.findByPhoneNumber(request.getPhonenumber().trim())
                .orElseThrow(() -> new RuntimeException("Mã xác nhận không hợp lệ hoặc đã hết hạn"));
        // ✏️ MỚI: chưa từng xin mã, hoặc mã đã dùng/đã bị xoá, hoặc quá hạn (isBefore(now) = hạn nằm trước hiện tại) => từ chối
        if(user.getResetCodeHash() == null || user.getResetCodeExpiry() == null
                || user.getResetCodeExpiry().isBefore(LocalDateTime.now())){
            throw new RuntimeException("Mã xác nhận không hợp lệ hoặc đã hết hạn");
        }
        // ✏️ MỚI: resetAttempts có thể null (chưa có) nên đổi về 0 để tránh NullPointerException
        int attempts = user.getResetAttempts() == null ? 0 : user.getResetAttempts();
        // ✏️ MỚI: BẢO MẬT chống dò mã (brute-force): mã chỉ có 1 triệu khả năng, nên sai từ 5 lần trở lên
        //   thì HUỶ luôn mã (xoá khỏi DB), bắt người dùng xin mã mới.
        if(attempts >= RESET_MAX_ATTEMPTS){
            clearResetCode(user);
            userRepository.save(user);
            throw new RuntimeException("Bạn đã nhập sai quá nhiều lần, vui lòng yêu cầu mã mới");
        }
        // ✏️ MỚI: matches(mã người nhập, hash trong DB) = băm mã người nhập rồi so với hash đã lưu (không thể so trực tiếp chuỗi).
        //   Sai => tăng bộ đếm sai lên 1, lưu lại rồi báo lỗi.
        if(!passwordEncoder.matches(request.getCode().trim(), user.getResetCodeHash())){
            user.setResetAttempts(attempts + 1);
            userRepository.save(user);
            throw new RuntimeException("Mã xác nhận không chính xác");
        }
        // ✏️ MỚI: mã đúng rồi => kiểm tra mật khẩu mới đủ mạnh, rồi băm (encode) trước khi lưu – tuyệt đối không lưu mật khẩu thô
        UserService.validatePasswordStrength(request.getNewPassword());
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        // ✏️ MỚI: xoá mã sau khi dùng để mã chỉ dùng được 1 lần (không thể tái sử dụng)
        clearResetCode(user);
        userRepository.save(user);
    }

    // ✏️ MỚI: hàm phụ – xoá toàn bộ thông tin mã đặt lại mật khẩu của user (hash, hạn, số lần sai)
    private static void clearResetCode(User user){
        user.setResetCodeHash(null);
        user.setResetCodeExpiry(null);
        user.setResetAttempts(null);
    }

    // ✏️ MỚI: hàm phụ – true nếu chuỗi null, rỗng, hoặc chỉ có khoảng trắng
    private static boolean isBlank(String value){
        return value == null || value.trim().isEmpty();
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
