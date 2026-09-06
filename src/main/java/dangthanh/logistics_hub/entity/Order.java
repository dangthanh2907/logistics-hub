package dangthanh.logistics_hub.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "Orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "orderId")
    private Long orderId;

    @Column(name = "TrackingNumber", unique = true, nullable = false)
    private String trackingNumber;

    @Column(name = "ItemDescription")
    private String itemDescription;

    @Column(name = "RecipientName", nullable = false)
    private String recipientName;

    @Column(name = "RecipientPhone", length = 15, nullable = false)
    private String recipientPhone;

    @Column(name = "RecipientAddress", nullable = false)
    private String recipientAddress;

    @Column(name = "CodAmount")
    private BigDecimal codAmount;

    @Column(name = "Status", length = 30)
    private String status = "PENDING"; //PENDING → ASSIGNED → DELIVERING → DELIVERED

    @ManyToOne
    @JoinColumn(name = "UserId",nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "DriveID",nullable = true)
    private DriverProfile driverprofile;

    @Column(name = "CreatedAt", updatable = false)
    @CreationTimestamp
    private LocalDateTime createdAt;

    // Hàm này sẽ tự động chạy ngay trước khi Hibernate lưu đơn hàng xuống Database
    @PrePersist
    protected void generateTrackingNumber() {
        if (this.trackingNumber == null) {
            String randomStr = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            this.trackingNumber = "LH-" + randomStr;
        }

        if (this.status == null) {
            this.status = "PENDING";
        }
    }


}
