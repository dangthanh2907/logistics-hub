package dangthanh.logistics_hub.service;

import dangthanh.logistics_hub.entity.Order;
import dangthanh.logistics_hub.entity.User;
import dangthanh.logistics_hub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service // báo cho springboot biết rằng đây là tầng xử lý nghiệp vụ
public class UserService {
    @Autowired
    private UserRepository userRepository;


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
        existingUser.setUsername(userdetail.getUsername());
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
    public List<User> searchUser(String keyword){
        if(keyword == null || keyword.trim().isEmpty()){
            throw new RuntimeException("Từ khoá tìm kiếm không được để trống");
        }
        List<User> users = userRepository.searchUser(keyword.trim());
        if(users.isEmpty()){
            throw new RuntimeException("Không tìm thấy user");
        }
        return users;
    }


}
