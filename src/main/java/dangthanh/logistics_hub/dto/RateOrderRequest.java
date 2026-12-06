package dangthanh.logistics_hub.dto;

import lombok.Data;

// ✏️ MỚI: body của PUT /api/orders/{orderId}/rate
// Sender gửi số sao (1-5) và nhận xét tuỳ chọn; OrderService sẽ lưu vào các cột Rating/RatingComment của bảng Orders.
@Data
public class RateOrderRequest {
    private Integer rating; // 1..5
    private String comment;
}
