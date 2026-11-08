package dangthanh.logistics_hub.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RegisterRequest {
    private String fullname;
    private String phonenumber;
    private String password;
    private String role;
    private String email;
    private String vehicle_type;
    private String vehicle_number;
}
