package dangthanh.logistics_hub.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

//class này để lấy token từ front end và goij hàm kiểm tra thẻ , mình gọi là anh bảo vệ cầm máy tạo thẻ và soi thẻ
@Component

public class JwtAuthenticationFilter extends OncePerRequestFilter { //OncePerRequestFilter class có sẵng phương thức để kiểm tra Jwt


    @Autowired // bean tự tìm class phù hợp để new Object
    private JwtUtils jwtUtils; // gọi máy tạo thẻ , lấy tên Phonenumber , kiểm tra signiture



    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException { // khai bào rằng hàm này có thể có lỗi ServletException : lỗi xử lý reqquest/ repsponse còn IOException : inout,output , hàm này khai báo răằng lỗi có thể đưau ra ngoài hàm và để cho hàm nơi gọi hàm này có thể xử lý, bởi vì try catch chỉ để bắt lỗi wjt thôi còn mọi lỗi khác nên để ở ngoaif
            try {
                //request gửi về back thường có dạng headers/Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.abc.xyz
                String headerAuth = request.getHeader("Authorization"); // lấy nội dung của thằng có tên là Authorization
                String jwt = null;
                if(headerAuth != null && headerAuth.startsWith("Bearer ")) // kiểm tra xem chuỗi token lấy ở headers/Authorization có rỗng không và cps phải bắt đầu bằng Bearer không
                {
                    jwt = headerAuth.substring(7);// cắt chuỗi string trong java lấy từ ký tự thứ 7 bắt đầu từ 0
                }
                if(jwt != null && jwtUtils.validateJwttoken(jwt) == true) //kiểm tra xem chuỗi cso trống không và gọi hàm kiểm tra xem chuỗi có úng chữ ký không
                {
                    String phoneNumber = jwtUtils.getphoneNumber(jwt); // gọi hàm lấy tên phoneNumber ra
                    String role = jwtUtils.getRole(jwt);
                    List<SimpleGrantedAuthority> authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + role)); //SimpleGrantedAuthority là một lớp của Spring Security dùng để biểu diễn một quyền.
                    // báo cho springboot biết rằng Phonenumber đã được xác thực và là ai
                    UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(phoneNumber,null,authorities); // tạo một auth để sau truền vào thì spring biết tên user
                    authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request)); // thêm request vào auth
                    SecurityContextHolder.getContext().setAuthentication(authenticationToken); //SecurityContextHolder là class có sẵng cảu sping đ truy cập thông tin bảo âmtj request hiện tại
                    //.getConText để lấy SecurityContext của SecurityContextHolder
                    //setAuthentication là gán biến ở trong đó vào Authentication ở authenticationToken
                    System.out.println("phoneNumber: " + phoneNumber);
                    System.out.println("Role: " + role);
                    System.out.println("Authorities: " + authorities);
                }

                filterChain.doFilter(request, response);// filterChain là 1 class của securityspring doFilter để chuyển tiếp qua bước lọc tiếp theo của springboot
            } catch (Exception e) {
                throw new RuntimeException(e);

            }
        }
}
