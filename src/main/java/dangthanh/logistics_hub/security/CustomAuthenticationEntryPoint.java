package dangthanh.logistics_hub.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {  //AuthenticationEntryPoint là interface có sẵn của springboot dùng để xử lý trường hợp người chưa đc xác thực hợp lệ nhưung lại truy cập API yêu cầu đăng nhập
    // hàm này thự hiện xử lý lỗi khi frontend bị hết hạn token đưa lỗi về json để app không bị văng
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, AuthenticationException authException) throws IOException, ServletException {
        response.setContentType(MediaType.APPLICATION_JSON_VALUE); // thiết lập kiểu dữ liệu trả về là dạng json
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);  // thiết lập mã trạng thái 401

        Map<String,Object> body = new HashMap<>(); // tạo 1 hashmap key có kiểu dữ lieệu là string còn value là 1 object , còn body là 1 tên biến để chứa map
        body.put("status", HttpStatus.UNAUTHORIZED.value());
        body.put("error", "Unauthorized");
        body.put("message", "Vui lòng đăng nhập!");
        body.put("path", request.getServletPath());

        ObjectMapper mapper = new ObjectMapper(); //ObjectMapper là 1 classcủa thư viện jackson thường dùng để chuyển object thành json hoc ngược lại
        mapper.writeValue(response.getOutputStream(), body); // viết vào respone để gửi về frontend, còn body alf cái mình tạo ở trên

    }
}
