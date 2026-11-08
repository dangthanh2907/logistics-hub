package dangthanh.logistics_hub.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;


@Entity // khai báo class này là 1 thực thể
@Table(name = "Users") // trỏ đến bảng user ở sql
@Data //lombok : tự động sinh setter getter
@NoArgsConstructor //lombok: tự đông sinh constructer rỗng
@AllArgsConstructor // lombok: tự động sinh constructer có đầy đủ tham số
@Builder //lombok : tạo đôối tượng dễ hơn
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "UserID")
    private Long user_Id;

    @Column(name = "Phone_number" , length = 50, unique = true , nullable = false)
    private String phoneNumber;

    @Column(name = "Fullname" , length = 50, unique = true , nullable = false)
    private String fullName;

    @Column(name = "PasswordHash", nullable = false)
    private  String passwordHash;

    @Column(name = "Role", length = 20,nullable = false )
    private String role;

    @Column(name = "Email", length = 225,nullable = false )
    private String email;

    @Column(name = "Status", length = 20,nullable = false )
    private String status;


    @Column(name = "Address")
    private String address;
}
