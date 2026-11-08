package dangthanh.logistics_hub.service;

import dangthanh.logistics_hub.dto.UserResposeDTO;
import dangthanh.logistics_hub.entity.DriverProfile;
import dangthanh.logistics_hub.entity.Order;
import dangthanh.logistics_hub.entity.User;
import dangthanh.logistics_hub.repository.DriverRepository;
import dangthanh.logistics_hub.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service // báo cho springboot biết rằng đây là tầng xử lý nghiệp vụ
public class UserService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DriverRepository driverRepository;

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

    //hafm tìm kiếm user theo username
    public UserResposeDTO searchUser(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String phonenumber = authentication.getName();// lấy  Phonenumber
        User user = userRepository.findByPhoneNumber(phonenumber).orElseThrow(() -> new RuntimeException("Không tìm thấy user"));
        System.out.println("Thong tin user khi request:"+ user);
        return convert(user);
    }


    //hàm lấy thông tin của user
    public UserResposeDTO convert(User user){

        DriverProfile driverProfile = driverRepository.findByUser(user).orElse(null);
        UserResposeDTO userResposeDTO = UserResposeDTO.builder()
                .fullName(user.getFullName())
                .phoneNumer(user.getPhoneNumber())
                .address(user.getAddress())
                .vehicleNumber(driverProfile.getVehicle_number())
                .vehicleType(driverProfile.getVehicle_type())
                .build();
        return userResposeDTO;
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
