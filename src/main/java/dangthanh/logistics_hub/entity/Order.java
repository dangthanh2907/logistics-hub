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

    @Column(name = "SenderName", nullable = false)
    private String senderName;

    @Column(name = "SenderPhone", length = 15, nullable = false)
    private String senderPhone;

    @Column(name = "SenderAddress", nullable = false)
    private String senderAddress;

    @Column(name = "Payment")
    private BigDecimal payment;

    @Column(name = "weight")
    private String weight;


    // ✏️ SỬA: thêm @Builder.Default. Vì class có @Builder (Lombok), nếu thiếu annotation này
    // thì khi tạo bằng Order.builder() giá trị mặc định "PENDING" bị bỏ qua và status = null.
    @Column(name = "Status", length = 30)
    @Builder.Default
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

    @Version
    @Column(name = "version")
    private Long version;

    @Column(name = "Note",nullable = true)
    private String note;

    // ✏️ MỚI: loại container. @Column(name=...) chọn tên cột trong bảng Orders, length = 50 là độ dài tối đa,
    // nullable = true nghĩa là cho phép để trống. Cột này tự được tạo nhờ ddl-auto=update.
    @Column(name = "ContainerTypes",nullable = true,length = 50)
    private String containerTypes;

    @Column(name = "PickupDeadline", nullable = true)
    private LocalDateTime pickupDeadline; // hạn đến kaasy hàng của tìa xế

    @Column(name = "AssignedAt")
    private LocalDateTime assignedAt;     // Giờ tài xế bấm nhận đơn

    @Column(name = "ArrivedPickupAt")
    private LocalDateTime arrivedPickupAt; // Giờ tài xế đến nơi lấy

    @Column(name = "PickedUpAt")
    private LocalDateTime pickedUpAt;      // Giờ đã lấy hàng

    @Column(name = "ArrivedDeliveryAt")
    private LocalDateTime arrivedDeliveryAt; // Giờ đã đến nơi giao

    @Column(name = "DeliveredAt")
    private LocalDateTime deliveredAt;

    // ✏️ SỬA: đổi @JoinColumn -> @Column. @JoinColumn chỉ dùng cho khoá ngoại (liên kết sang bảng khác như @ManyToOne),
    // còn SealNumber (số seal) chỉ là 1 chuỗi thường nên phải dùng @Column.
    @Column(name = "SealNumber",nullable = true)
    private String sealNumber;

    @Column(length = 1000)
    private String imageUrl;

    // ✏️ MỚI: sender đánh giá tài xế sau khi đơn DELIVERED (1-5 sao), mỗi đơn chỉ đánh giá 1 lần
    // 3 cột Rating / RatingComment / RatedAt là cột MỚI của bảng Orders, Hibernate tự thêm khi chạy lại
    // server nhờ ddl-auto=update (không cần tự viết lệnh ALTER TABLE).
    // Dùng Integer (không phải int) vì đơn chưa đánh giá thì giá trị là null.
    @Column(name = "Rating")
    private Integer rating;

    // nhận xét chữ của sender, tối đa 500 ký tự
    @Column(name = "RatingComment", length = 500)
    private String ratingComment;

    // thời điểm sender bấm đánh giá
    @Column(name = "RatedAt")
    private LocalDateTime ratedAt;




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
