package dangthanh.logistics_hub.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

// class này để chứa token và role
@Data
@AllArgsConstructor
public class JwtResponse {
    private String token;
    private String role;

}
