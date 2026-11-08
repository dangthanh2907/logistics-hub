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
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String path = request.getRequestURI();
        if (path.startsWith("/api/auth/")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String headerAuth = request.getHeader("Authorization");
            if (headerAuth != null && headerAuth.startsWith("Bearer ")) {
                String jwt = headerAuth.substring(7);
                if (jwtUtils.validateJwttoken(jwt)) {
                    String phoneNumber = jwtUtils.getphoneNumber(jwt);
                    String role = jwtUtils.getRole(jwt);
                    var authorities = List.of(new SimpleGrantedAuthority("ROLE_" + role));
                    var auth = new UsernamePasswordAuthenticationToken(phoneNumber, null, authorities);
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
        } catch (Exception e) {
            SecurityContextHolder.clearContext(); // token lỗi thì coi như chưa đăng nhập
        }

        filterChain.doFilter(request, response); // nằm NGOÀI try
    }
}
