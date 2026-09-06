

package dangthanh.logistics_hub.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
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
    private BigDecimal codAmount;
    private String status;

    private String senderName;
    private String senderPhone;
    private String senderAddress;

    private String driverName;
    private String driverPhone;
    private String driverLicensePlate;

}
