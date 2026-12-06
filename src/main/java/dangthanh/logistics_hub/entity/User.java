package dangthanh.logistics_hub.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

    // ✏️ SỬA: bỏ unique = true, 2 người trùng họ tên vẫn phải đăng ký được (SĐT mới là định danh)
    // Lưu ý: ddl-auto=update KHÔNG tự xoá ràng buộc unique cũ; nếu DB nào đã có unique trên Fullname thì phải DROP tay
    // Giải thích: unique = true nghĩa là DB không cho 2 dòng có cùng giá trị cột này. Họ tên thì có thể trùng
    // (nhiều người tên giống nhau) nên bỏ đi; phoneNumber ở trên vẫn unique để làm định danh đăng nhập.
    @Column(name = "Fullname" , length = 50, nullable = false)
    private String fullName;

    // ✏️ MỚI: @JsonIgnore = khi chuyển User thành JSON trả về client thì BỎ QUA trường này,
    // để mã băm mật khẩu không bao giờ bị lộ ra ngoài (ví dụ qua GET /api/users).
    @JsonIgnore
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

    // ✏️ MỚI: quên mật khẩu. Chỉ lưu HASH của mã OTP gửi qua email, kèm hạn dùng và số lần nhập sai
    // Vì sao lưu hash? Giống mật khẩu: lỡ lộ DB cũng không biết mã thật. 3 cột này (ResetCodeHash,
    // ResetCodeExpiry, ResetAttempts) là cột MỚI của bảng Users, tự tạo nhờ ddl-auto=update.
    // @JsonIgnore ở cả 3 trường: không bao giờ trả các dữ liệu bảo mật này ra JSON.
    // resetCodeHash: mã đã băm | resetCodeExpiry: hạn dùng (10 phút) | resetAttempts: số lần nhập sai (quá 5 thì huỷ mã)
    @JsonIgnore
    @Column(name = "ResetCodeHash")
    private String resetCodeHash;

    @JsonIgnore
    @Column(name = "ResetCodeExpiry")
    private LocalDateTime resetCodeExpiry;

    @JsonIgnore
    @Column(name = "ResetAttempts")
    private Integer resetAttempts;
}
