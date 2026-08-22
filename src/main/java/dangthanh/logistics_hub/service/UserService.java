package dangthanh.logistics_hub.service;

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
        return userRepository.save(existingUser); // gọi userRepo để thực hiện với database và lưu
    }

}
