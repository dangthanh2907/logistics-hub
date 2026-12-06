

package dangthanh.logistics_hub.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor //lombok: tự đông sinh constructer rỗng
@AllArgsConstructor // lombok: tự động sinh constructer có đầy đủ tham số
public class OrderResponseDTO {
    private Long orderId;
    private String trackingNumber;
    private String itemDescription;
    private String recipientName;
    private String recipientPhone;
    private String recipientAddress;
    private BigDecimal payment;
    private String status;
    private String note;
    private String weight;
    private String sealNumber;
    private String imageUrl;
    // ✏️ MỚI: loại container của đơn (map từ Order.containerTypes) để app hiển thị
    private String containerTypes;


    private LocalDateTime createdAt;
    private LocalDateTime assignedAt;
    private LocalDateTime arrivedPickupAt;
    private LocalDateTime pickedUpAt;
    private LocalDateTime arrivedDeliveryAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime pickupDeadline;

    private String senderName;
    private String fullName;
    private String senderPhone;
    private String senderAddress;


    private String driverName;
    private String driverPhone;

    // ✏️ MỚI: thông tin đánh giá của sender (map từ Order.rating/ratingComment/ratedAt) để app biết đơn đã được đánh giá chưa.
    // rating = null nghĩa là chưa đánh giá; Integer (không phải int) để có thể chứa null.
    private Integer rating;
    private String ratingComment;
    private LocalDateTime ratedAt;

}
