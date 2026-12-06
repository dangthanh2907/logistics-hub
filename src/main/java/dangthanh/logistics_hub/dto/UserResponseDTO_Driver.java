package dangthanh.logistics_hub.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor //lombok: tự đông sinh constructer rỗng
@AllArgsConstructor // lombok: tự động sinh constructer có đầy đủ tham số
// ✏️ MỚI: DTO trả hồ sơ của TÀI XẾ cho app (đổi tên từ UserResposeDTO, vì giờ có thêm bản riêng cho sender).
// Khác entity User (map bảng DB, chứa cả passwordHash...), DTO chỉ chứa các trường app cần hiển thị.
// Tên biến trở thành key trong JSON trả về, nên tên sai chính tả = app đọc sai key.
public class UserResponseDTO_Driver {
    private String phoneNumber; // ✏️ SỬA: typo phoneNumer -> JSON trả về key sai, app không đọc được
    private String fullName;
    private String address;
    private String vehicleType;
    private String vehicleNumber;
    private String statusWork; // ✏️ MỚI: OFFLINE / AVAILABLE / BUSY để app hiển thị nút trực ca
    private String email; // ✏️ MỚI: hiển thị + sửa ở màn Cá nhân
    private Double averageRating; // ✏️ MỚI: điểm đánh giá trung bình (null = chưa có đánh giá)
    private Long ratingCount;
}
