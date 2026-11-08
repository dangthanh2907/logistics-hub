package dangthanh.logistics_hub.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor //lombok: tự đông sinh constructer rỗng
@AllArgsConstructor // lombok: tự động sinh constructer có đầy đủ tham số
public class UserResposeDTO {
    private String phoneNumer;
    private String fullName;
    private String address;
    private String vehicleType;
    private String vehicleNumber;
}
