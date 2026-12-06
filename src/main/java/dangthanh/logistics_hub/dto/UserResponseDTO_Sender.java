package dangthanh.logistics_hub.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor //lombok: tự đông sinh constructer rỗng
@AllArgsConstructor
// ✏️ MỚI: DTO trả hồ sơ của SENDER (người gửi hàng) cho app: họ tên, SĐT, địa chỉ, email.
// Không có vehicleType/vehicleNumber như bản của tài xế vì sender không có xe.
public class UserResponseDTO_Sender {
    private String fullName;
    private String phoneNumber;
    private String address;
    private String email; // ✏️ MỚI: hiển thị + sửa ở màn Cá nhân
}
