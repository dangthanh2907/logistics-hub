package dangthanh.logistics_hub.security;
//class máy tạo thẻ

import dangthanh.logistics_hub.dto.JwtResponse;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
@Component
public class JwtUtils {
    // ✏️ SỬA: trước đây khóa bí mật (secret) viết cứng ngay trong code -> ai xem code cũng thấy, rất nguy hiểm.
    // Giờ Spring đọc giá trị "jwt.secret" từ application.properties (hoặc biến môi trường) rồi gán vào biến này.
    // Vì giá trị được gán lúc chạy nên biến không còn là "final" nữa.
    @Value("${jwt.secret}")
    private String jwtSecret;
    private final int timeToken = 86400000; // thẻ có hạn dùng 24 tiếng

    //hàm tạo 1 thẻ mới
    public String genarateJwtToken(String phoneNumber,String role){// jwt là 1 cái thẻ để đăng nhập có dạng string nên trả về string
        return Jwts.builder()
                .setSubject(phoneNumber)// token của user nào
                .setIssuedAt(new Date())// cấp lucs nào
                .claim("role", role) // đính kèm role vào thẻ
                .setExpiration(new Date(new Date().getTime() + timeToken)) // thời gian hêết hạn lúc nào ly thời gian tạo thẻ cộng thêm 24h để mà có sử dụng trong 24 h là hết hạn
                .signWith(Keys.hmacShaKeyFor(jwtSecret .getBytes()), SignatureAlgorithm.HS256) // gán Signature = cách dùng jwtSecret chuyển thành byte đưa vào hmacShaKeyFor thành SecretKey  sau đó dùng HS256 để ký SecretKey + header + payload thành Signature
                .compact(); // hoàn thành JWT và chuyển thành string
    }

    //hàm để lấy Phonenumber ra khỏi JWT và kiểm tra xem có đúng chữ ký không
    public String getphoneNumber(String token){
        return Jwts.parserBuilder() //parserBuilder()dđể tạo 1 công cụ để mà đọc và kiếm tra Jwt
                .setSigningKey(Keys.hmacShaKeyFor(jwtSecret .getBytes())) //setSigningKey để cho jwt bết là hãy lấy cái scretkey ở chỗ mình truyền vào  hãy lấy nó ra để lát nữa kiểm tra token
                .build() // hoàn thành các thiết lập
                .parseClaimsJws(token) // nhận JWT frontend gửi lên, kiểm tra Signature bằng SecretKey đã thiết lập ở setSigningKey()
                .getBody() //lấy phần dữ liệu
                .getSubject(); //lấy phần Phonenumber ở trong token fronend gửi lên ra

    }
    // hàm kiểm tra xem token có hợp lệ không để code khác sử dụng vì .parseClaimsJws không trả về true/false nos chỉ thức hiện không có exception và tr về true
    public boolean validateJwttoken(String authtoken){
        try {
            Jwts.parserBuilder()
                    .setSigningKey(Keys.hmacShaKeyFor(jwtSecret .getBytes()))
                    .build()
                    .parseClaimsJws(authtoken);
                    return true;
        }
        catch (Exception ex){
            return false;
        }
    }

    // hàm lấy role ra để gắn vào auth
    public String getRole(String token){
        return Jwts.parserBuilder() //parserBuilder()dđể tạo 1 công cụ để mà đọc và kiếm tra Jwt
                .setSigningKey(Keys.hmacShaKeyFor(jwtSecret .getBytes())) //setSigningKey để cho jwt bết là hãy lấy cái scretkey ở chỗ mình truyền vào  hãy lấy nó ra để lát nữa kiểm tra token
                .build() // hoàn thành các thiết lập
                .parseClaimsJws(token) // nhận JWT frontend gửi lên, kiểm tra Signature bằng SecretKey đã thiết lập ở setSigningKey()
                .getBody() //lấy phần dữ liệu
                .get("role",String.class);//String.class là khai báo kiểu dữu liệu muốn lấy

    }
}
