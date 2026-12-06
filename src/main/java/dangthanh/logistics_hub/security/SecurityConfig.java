package dangthanh.logistics_hub.security;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
// mình gọi class này là nội quy cảu cả toà nhà này
@Configuration // khái báo đây là class cấu hình
@EnableWebSecurity // báo cho springboot rằng sử dụng hệ thống bảo mật của Spring Security để kiểm tra các request HTTP
@EnableMethodSecurity // khai báo kích hoạt bảo mật tới từng hàm (Method)
public class SecurityConfig {
    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter; // gọi anh bảo vệ ra để đặt ảnh vào chuỗi security

    @Autowired
    private CustomAccessDeniedHandler accessDeniedHandler;

    @Autowired
    private CustomAuthenticationEntryPoint customAuthenticationEntryPoint;

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder(); // sử dụng thuật toán BCrypt để băm mật khẩu
    }
    @Bean//tự chạy method này và đưa object mà method trả về vào spring container để quản lý
    public SecurityFilterChain securityFilterChain(HttpSecurity http  )throws Exception{//HttpSecurity đối tượng dùng để cấu hình bảo mâtj cho các http  request
        http //khai báo với springboot rằng hãy cấu hình theo dưới dây
                .csrf(AbstractHttpConfigurer::disable) //tắt cơ chế bảo vệ web trueyeefn thống , web truyền thống thường gửi ằng cookie nên có nó để kiểm tra nhưng giờ dùng jwt
                // ✏️ MỚI: bật CORS (cho phép web/app ở domain khác gọi API). withDefaults() = dùng cấu hình mặc định,
                // nếu thiếu dòng này Spring Security sẽ chặn request CORS trước khi @CrossOrigin kịp xử lý.
                .cors(Customizer.withDefaults()) // cho @CrossOrigin hoạt động cùng Spring Security
                // ✏️ MỚI: STATELESS = server không lưu session (không nhớ người dùng giữa các request),
                // mỗi request phải tự gửi kèm token JWT để chứng minh danh tính.
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) //không tạo session, chỉ dùng JWT
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(customAuthenticationEntryPoint) // Bắt lỗi 401 hết hạn
                        .accessDeniedHandler(accessDeniedHandler)     // Bắt lỗi 403 co token nhưng không đủ quyền
                )

                .authorizeHttpRequests( // authorizeHttpRequests là phương thức dùng để cấu hình quyền truy cập cho các http n sẽ cùng cung 1 đối tượng để cấu hình
                    auth -> auth
                            .requestMatchers("/api/auth/**", "/error").permitAll() //requestMatchers dùng để chọn những cái request nào sẽ đuocwj áp dụng
                            .anyRequest().authenticated() // các request khác càn phải có xác nhận mới được đi qua
                );

        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build(); // hoàn thaành cấu hình trả về 1 SecurityFilterChain

    }
}
