package dangthanh.logistics_hub.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DriverEarningsDTO {
    private int month;
    private int year;
    private BigDecimal totalEarnings;
    private Long completedTrips;
    private Long total_trip;
    private Double averageRating; // ✏️ MỚI: null khi chưa có đơn nào được đánh giá
    // Dùng Double/Long (kiểu object) chứ không phải double/long vì kiểu object mới có thể là null.
    // averageRating lấy từ OrderRepository.average_rating (điểm sao trung bình của tài xế)
    // ✏️ MỚI: ratingCount = số lượt đã được đánh giá, lấy từ OrderRepository.rating_count
    private Long ratingCount;
}
