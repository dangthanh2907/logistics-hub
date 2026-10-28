package dangthanh.logistics_hub.dto;

import lombok.Data;
// class này để lưu thông tin khi đăng nhap
@Data // tự động sinh setter getter
public class LoginRequest {
    private String phonenumber;
    private String password;
}
