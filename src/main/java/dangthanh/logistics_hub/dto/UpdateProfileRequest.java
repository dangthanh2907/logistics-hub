package dangthanh.logistics_hub.dto;

import lombok.Data;

// ✏️ MỚI: body của PUT /api/users/me (sender + driver tự cập nhật thông tin)
// Trường nào null thì giữ nguyên; vehicleType/vehicleNumber chỉ áp dụng cho DRIVER
// Lý do dùng DTO riêng thay vì nhận cả entity User: người dùng chỉ được sửa vài trường này,
// không thể tự đổi role, status, passwordHash... (tránh bị lợi dụng sửa dữ liệu nhạy cảm).
@Data
public class UpdateProfileRequest {
    private String fullName;
    private String email;
    private String address;
    private String vehicleType;
    private String vehicleNumber;
}
