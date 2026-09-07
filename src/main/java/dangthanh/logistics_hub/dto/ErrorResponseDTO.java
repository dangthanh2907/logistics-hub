package dangthanh.logistics_hub.dto;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data //lombok : tự động sinh setter getter
@Builder //tạo đối tượng dễ hơn
@NoArgsConstructor //lombok: tự đông sinh constructer rỗng
@AllArgsConstructor // lombok: tự động sinh constructer có đầy đủ tham số
public class ErrorResponseDTO {
    private int statusCode;
    private String message;
    private String timestamp;
}
