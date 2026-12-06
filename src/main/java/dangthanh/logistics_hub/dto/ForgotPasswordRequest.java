package dangthanh.logistics_hub.dto;

import lombok.Data;

// ✏️ MỚI: body của POST /api/auth/forgot-password (bước 1: gửi mã về email)
// và POST /api/auth/reset-password (bước 2: nhập mã + mật khẩu mới)
// 1 DTO dùng chung cho 2 bước nên mỗi bước chỉ điền một số trường:
//   - Bước 1 (forgot-password): phonenumber + email (để xác minh đúng chủ tài khoản)
//   - Bước 2 (reset-password):  phonenumber + code (mã 6 số trong email) + newPassword
// Trường không gửi trong JSON sẽ là null.
@Data
public class ForgotPasswordRequest {
    private String phonenumber;
    private String email;
    private String code;
    private String newPassword;
}
