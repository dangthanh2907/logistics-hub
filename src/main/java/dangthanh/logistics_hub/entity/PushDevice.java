package dangthanh.logistics_hub.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "PushDevices")
public class PushDevice {
    @Id
    @Column(length = 255)
    private String expoPushToken;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "UserID", nullable = false)
    private User sender;

    protected PushDevice() {}

    public PushDevice(String token, User sender) {
        this.expoPushToken = token;
        this.sender = sender;
    }
}
