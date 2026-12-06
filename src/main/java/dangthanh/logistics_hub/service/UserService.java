package dangthanh.logistics_hub.service;

import dangthanh.logistics_hub.dto.ChangePasswordRequest;
import dangthanh.logistics_hub.dto.UpdateProfileRequest;
import dangthanh.logistics_hub.dto.UserResponseDTO_Sender;
import dangthanh.logistics_hub.dto.UserResponseDTO_Driver;
import dangthanh.logistics_hub.entity.DriverProfile;
import dangthanh.logistics_hub.entity.User;
import dangthanh.logistics_hub.repository.DriverRepository;
import dangthanh.logistics_hub.repository.OrderRepository;
import dangthanh.logistics_hub.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

@Slf4j
@Service // báo cho springboot biết rằng đây là tầng xử lý nghiệp vụ
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // ✏️ MỚI: Pattern = "khuôn" regex (biểu thức chính quy) để kiểm tra email có dạng ten@tenmien.xx hay không.
    //   Compile 1 lần rồi dùng lại (static final) cho nhanh.
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    //hàm lấy các user
    public List<User> getAlluser(){
        return userRepository.findAll(); // lấy tất cả user
    }


    //hàm tạo mới user
    public User create_user(User user){
        return userRepository.save(user); // lưu user
    }


    //hàm update user
    public User updateUser(Long id,User userdetail){
        User existingUser = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy user với id: "+ id));
        existingUser.setPhoneNumber(userdetail.getPhoneNumber());
        existingUser.setRole(userdetail.getRole());
        existingUser.setStatus(userdetail.getStatus());
        existingUser.setAddress(userdetail.getAddress());
        return userRepository.save(existingUser); // gọi userRepo để thực hiện với database và lưu
    }


    //hàm vô hiệu hoá user
    public User deactivateUser(Long id){
        User existingUser = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy user với id: "+ id) );
        existingUser.setStatus("INACTIVE");
        return userRepository.save(existingUser);
    }

    //hàm kích hoajt lại user
    public User reactivateUser(Long id){
        User existingUser = userRepository.findById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy user với id: "+ id) );
        existingUser.setStatus("ACTIVE");
        return userRepository.save(existingUser);
    }

    //hafm tìm kiếm user theo nuberphone cho driver
    public UserResponseDTO_Driver searchUser_driver(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String phonenumber = authentication.getName();// lấy  Phonenumber
        User user = userRepository.findByPhoneNumber(phonenumber).orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
        // ✏️ SỬA (đợt 3): đã xoá System.out.println in cả object User (SĐT, email) mỗi lần gọi API
        //   (lý do: không in thông tin cá nhân ra log vì lộ dữ liệu nhạy cảm)
        // ✏️ SỬA: SecurityContextHolder = nơi Spring Security giữ thông tin người đang đăng nhập (đã được JWT filter điền sẵn);
        //   authentication.getName() ở trên trả về SĐT lấy từ token. Hàm đổi tên thành searchUser_driver để tách riêng với sender.
        return convert_driver(user);
    }

    //hafm tìm kiếm user theo numberphone cho sender
    // ✏️ MỚI: bản dành cho SENDER (người gửi hàng): cũng lấy SĐT từ người đang đăng nhập rồi tìm user trong DB,
    //   nhưng trả về DTO của sender (không có thông tin xe/đánh giá của tài xế).
    public UserResponseDTO_Sender  searchUser_sender(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String phonenumber = authentication.getName();// lấy  Phonenumber
        User user = userRepository.findByPhoneNumber(phonenumber).orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
        // ✏️ SỬA (đợt 3): đã xoá System.out.println in cả object User mỗi lần gọi API
        return convert_sender(user);
    }


    //hàm lấy thông tin của driver
    public UserResponseDTO_Driver convert_driver(User user){

        DriverProfile driverProfile = driverRepository.findByUser(user).orElse(null);
        // ✏️ SỬA: kiểm tra null, trước đây user không có DriverProfile sẽ NullPointerException (500)
        // ✏️ SỬA: orElse(null) ở trên = nếu không tìm thấy hồ sơ tài xế thì trả null (thay vì ném lỗi).
        //   Vì vậy mỗi dòng bên dưới dùng "điều kiện ? giá trị : null" (toán tử ba ngôi): có hồ sơ thì lấy, không có thì null.
        // ✏️ MỚI: averageRating / ratingCount = điểm sao trung bình và số lượt đánh giá của tài xế này,
        //   được tính bằng câu query trong OrderRepository (dựa trên các đơn đã giao mà sender đã chấm sao).
        UserResponseDTO_Driver userResposeDTODriver = UserResponseDTO_Driver.builder()
                .fullName(user.getFullName())
                .phoneNumber(user.getPhoneNumber())
                .address(user.getAddress())
                .vehicleNumber(driverProfile != null ? driverProfile.getVehicle_number() : null)
                .vehicleType(driverProfile != null ? driverProfile.getVehicle_type() : null)
                .statusWork(driverProfile != null ? driverProfile.getStatus_work() : null)
                .email(user.getEmail())
                .averageRating(orderRepository.average_rating(user.getPhoneNumber()))
                .ratingCount(orderRepository.rating_count(user.getPhoneNumber()))
                .build();
        return userResposeDTODriver;
    }

    //hàm ấy thông tin của sender
    public UserResponseDTO_Sender convert_sender(User user){

       // User sender = userRepository.findByPhoneNumber().orElse(null);
        UserResponseDTO_Sender userResponseDTOSender = UserResponseDTO_Sender.builder()
                .fullName(user.getFullName())
                .phoneNumber(user.getPhoneNumber())
                .address(user.getAddress())
                .email(user.getEmail())
                .build();
        return userResponseDTOSender;
    }

    // ✏️ MỚI: người dùng đang đăng nhập tự cập nhật thông tin (họ tên, email, địa chỉ; tài xế thêm loại xe/biển số).
    // Trả về DTO đúng theo role để app cập nhật lại màn hình.
    // ✏️ MỚI: @Transactional = gói cả hàm trong 1 giao dịch DB: nếu giữa chừng có lỗi (vd biển số quá dài sau khi đã đổi tên)
    //   thì mọi thay đổi bị hoàn tác, không bị cập nhật dở dang. Trả về Object vì kiểu DTO phụ thuộc role (driver hay sender).
    @Transactional
    public Object updateMe(UpdateProfileRequest request){
        // ✏️ MỚI: lấy user từ token đăng nhập (xem currentUser) – chỉ sửa được thông tin CỦA CHÍNH MÌNH, không truyền id từ client
        User user = currentUser();
        if(request == null){
            throw new RuntimeException("Thiếu dữ liệu cập nhật");
        }
        // ✏️ MỚI: quy ước "null = giữ nguyên": field nào client không gửi (null) thì bỏ qua, không ghi đè dữ liệu cũ
        if(request.getFullName() != null){
            String fullName = request.getFullName().trim();
            // ✏️ MỚI: validate – họ tên không được rỗng và tối đa 50 ký tự (khớp độ dài cột trong DB)
            if(fullName.isEmpty() || fullName.length() > 50){
                throw new RuntimeException("Họ tên không được để trống và tối đa 50 ký tự");
            }
            user.setFullName(fullName);
        }
        if(request.getEmail() != null){
            String email = request.getEmail().trim();
            // ✏️ MỚI: matcher(email).matches() = kiểm tra toàn bộ chuỗi có đúng khuôn email không
            if(!EMAIL_PATTERN.matcher(email).matches()){
                throw new RuntimeException("Email không hợp lệ");
            }
            user.setEmail(email);
        }
        if(request.getAddress() != null){
            String address = request.getAddress().trim();
            if(address.length() > 255){
                throw new RuntimeException("Địa chỉ tối đa 255 ký tự");
            }
            // ✏️ MỚI: địa chỉ rỗng thì lưu null (xoá địa chỉ) thay vì lưu chuỗi rỗng
            user.setAddress(address.isEmpty() ? null : address);
        }
        userRepository.save(user); // lưu thông tin chung của user xuống DB

        // ✏️ MỚI: viết "DRIVER".equals(...) (hằng số đứng trước) để nếu role bị null cũng không gây NullPointerException
        if("DRIVER".equals(user.getRole())){
            // ✏️ MỚI: tài xế có thêm hồ sơ xe riêng (DriverProfile); orElse(null) = không có hồ sơ thì bỏ qua phần xe
            DriverProfile driverProfile = driverRepository.findByUser(user).orElse(null);
            if(driverProfile != null){
                if(request.getVehicleType() != null){
                    driverProfile.setVehicle_type(trimToNull(request.getVehicleType(), 100, "Loại xe"));
                }
                if(request.getVehicleNumber() != null){
                    driverProfile.setVehicle_number(trimToNull(request.getVehicleNumber(), 100, "Biển số xe"));
                }
                driverRepository.save(driverProfile);
            }
            return convert_driver(user); // trả DTO tài xế để app cập nhật lại màn hình
        }
        return convert_sender(user); // người gửi hàng thì trả DTO sender
    }

    // ✏️ MỚI: đổi mật khẩu khi đã đăng nhập, phải nhập đúng mật khẩu hiện tại
    // ✏️ MỚI: @Transactional ở đây (jakarta) có cùng ý nghĩa: lưu thành công cả hoặc không lưu gì.
    @Transactional
    public void changePassword(ChangePasswordRequest request){
        User user = currentUser(); // người đang đăng nhập
        if(request == null || request.getCurrentPassword() == null || request.getNewPassword() == null){
            throw new RuntimeException("Vui lòng nhập đầy đủ mật khẩu hiện tại và mật khẩu mới");
        }
        // ✏️ MỚI: BẢO MẬT – phải biết mật khẩu cũ mới được đổi (phòng người khác cầm điện thoại đang mở sẵn app).
        //   BCrypt (passwordEncoder) chỉ lưu hash, nên dùng matches(mật khẩu thô, hash) để so sánh, không thể "giải mã".
        if(!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())){
            throw new RuntimeException("Mật khẩu hiện tại không chính xác");
        }
        // ✏️ MỚI: mật khẩu mới phải khác mật khẩu cũ (so sánh mật khẩu mới với hash hiện tại)
        if(passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())){
            throw new RuntimeException("Mật khẩu mới phải khác mật khẩu hiện tại");
        }
        validatePasswordStrength(request.getNewPassword()); // mật khẩu mới phải đủ mạnh
        // ✏️ MỚI: encode = băm BCrypt mật khẩu mới trước khi lưu, không bao giờ lưu mật khẩu thô
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
    }

    // cùng quy tắc với màn đăng ký ở app: >= 8 ký tự, có chữ hoa, chữ số, ký tự đặc biệt
    // ✏️ MỚI: static = gọi được không cần tạo đối tượng (AuthService.resetPassword cũng dùng chung hàm này).
    //   matches(".*[A-Z].*") là regex: ".*" = bất kỳ ký tự nào, [A-Z] = có ít nhất 1 chữ hoa; [0-9] = chữ số;
    //   [^A-Za-z0-9] = ký tự KHÁC chữ và số, tức ký tự đặc biệt.
    public static void validatePasswordStrength(String password){
        if(password == null
                || password.length() < 8
                || !password.matches(".*[A-Z].*")
                || !password.matches(".*[0-9].*")
                || !password.matches(".*[^A-Za-z0-9].*")){
            throw new RuntimeException("Mật khẩu cần tối thiểu 8 ký tự, gồm chữ hoa, chữ số và ký tự đặc biệt");
        }
    }

    // ✏️ MỚI: hàm phụ – lấy user đang đăng nhập: SecurityContextHolder chứa thông tin xác thực của request hiện tại
    //   (do JWT filter điền từ token); getName() là SĐT. Không thấy trong DB thì ném lỗi.
    private User currentUser(){
        String phonenumber = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByPhoneNumber(phonenumber).orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
    }

    // ✏️ MỚI: hàm phụ – cắt khoảng trắng, báo lỗi nếu dài quá maxLength (fieldName để thông báo lỗi dễ hiểu),
    //   chuỗi rỗng thì trả null để DB lưu "không có dữ liệu"
    private static String trimToNull(String value, int maxLength, String fieldName){
        String trimmed = value.trim();
        if(trimmed.length() > maxLength){
            throw new RuntimeException(fieldName + " tối đa " + maxLength + " ký tự");
        }
        return trimmed.isEmpty() ? null : trimmed;
    }
//    public List<User> searchUser(String keyword){
//        if(keyword == null || keyword.trim().isEmpty()){
//            throw new RuntimeException("Từ khoá tìm kiếm không được để trống");
//        }
//        List<User> users = userRepository.searchUser(keyword.trim());
//        if(users.isEmpty()){
//            throw new RuntimeException("Không tìm thấy user");
//        }
//        return users;
//    }


}
