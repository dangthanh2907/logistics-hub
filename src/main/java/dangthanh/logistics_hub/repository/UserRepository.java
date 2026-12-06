package dangthanh.logistics_hub.repository;


import dangthanh.logistics_hub.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {

    // phương thức tìm kiếm user , vì reposi làm việc với database nên đặt truy vn ở đây
//    @Query("SELECT u FROM User u WHERE u.Fullname LIKE %:keyword%  OR u.phoneNumber LIKE %:keyword% OR  u.role LIKE %:keyword%")
//    List<User> searchUser(@Param("keyword") String keyword); //param để lấy keywold để vào câu query


    // ✏️ SỬA: chỉ đổi tên tham số fullname -> phoneNumber cho đúng nghĩa (hàm vốn tìm theo số điện thoại, logic không đổi).
    // Spring Data tự sinh truy vấn từ tên hàm: findBy + PhoneNumber => WHERE phoneNumber = ?
    Optional<User> findByPhoneNumber(String phoneNumber);// optional là 1 class java dùng để chưuas 1  giá trị có thể có hoặc không có, bởi vì chỉ tùm đúng 1 user nên dùng findby
}

