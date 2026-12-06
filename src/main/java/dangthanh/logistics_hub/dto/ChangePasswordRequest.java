package dangthanh.logistics_hub.dto;

import lombok.Data;

// ✏️ MỚI: body của PUT /api/users/me/password
// DTO (Data Transfer Object) = class "hộp đựng dữ liệu" để nhận/gửi qua API, không gắn với bảng DB.
// @Data (Lombok) tự sinh getter/setter, để Spring điền JSON vào các trường bên dưới.
// JSON mẫu: {"currentPassword": "mật khẩu cũ", "newPassword": "mật khẩu mới"}
@Data
public class ChangePasswordRequest {
    private String currentPassword;
    private String newPassword;
}
