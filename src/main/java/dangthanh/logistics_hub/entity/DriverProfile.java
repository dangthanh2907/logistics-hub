package dangthanh.logistics_hub.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "DriverProfile")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class DriverProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DriveID")
    private Long driveid;


    @OneToOne // một tài khảon user chỉ có 1 tài xế , 1 tài xế chỉ có 1 tài khoản user
    @JoinColumn(name = "UserID", nullable = false, unique = true)
    private User user;


    @Column(name = "LicensePlace", length = 20, nullable = false)
    private String licensePlace;

    @Column(name = "Vehicletype", length = 50)
    private String vehicletype;

    @Column(name = "DrivingLicese", length = 50)
    private  String drivinglicese;

    @Column(name = "Location_current",length = 100)
    private String location_current;

    @Column(name = "Status_work", length = 20)
    private String status_work = "OFFLINE"; //AVAILABLE ,BUSY,AVAILABLE


    @Column(name = "LicenseFrontUrl",length = 1000)
    private String licenseFrontUrl; // Ảnh mặt trước bằng lái

    @Column(name = "LicenseBackUrl",length = 1000)
    private String licenseBackUrl;  // Ảnh mặt sau bằng lái

    @Column(name = "Vehicle_registrationFrontUrl",length = 1000)
    private String vehicle_registrationFrontUrl; // Ảnh mặt trước giấy tờ xe

    @Column(name = "Vehicle_registrationBackUrl",length = 1000)
    private String vehicle_registrationBackUrl;  // Ảnh mặt sau giấy tờ xe



}
