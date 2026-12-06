package dangthanh.logistics_hub.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

// ✏️ MỚI: gửi email (hiện dùng cho mã quên mật khẩu).
// SMTP cấu hình ở application.properties (spring.mail.*, lấy từ biến môi trường MAIL_USERNAME / MAIL_PASSWORD).
// Chưa có MAIL_USERNAME/MAIL_PASSWORD (môi trường dev) => in mã ra log server để vẫn test được luồng.
@Slf4j
@Service
public class EmailService {

    // ✏️ MỚI: ObjectProvider = "người giao hàng lười": chỉ lấy JavaMailSender khi cần và cho phép nó KHÔNG tồn tại
    //   (nếu dùng @Autowired trực tiếp mà chưa cấu hình mail thì app sẽ lỗi khi khởi động).
    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final String from;            // địa chỉ email người gửi
    private final boolean smtpConfigured; // true nếu đã có đủ tài khoản + mật khẩu SMTP

    // ✏️ MỚI: constructor injection – Spring truyền các giá trị vào khi tạo đối tượng.
    //   @Value("${tên:mặc định}") đọc cấu hình từ application.properties / biến môi trường;
    //   phần sau dấu ":" để trống nghĩa là nếu không có cấu hình thì dùng chuỗi rỗng "" (không báo lỗi).
    public EmailService(ObjectProvider<JavaMailSender> mailSenderProvider,
                        @Value("${spring.mail.username:}") String username,
                        @Value("${spring.mail.password:}") String password,
                        @Value("${app.mail.from:}") String fromOverride) {
        this.mailSenderProvider = mailSenderProvider;
        // ✏️ MỚI: chỉ coi là "đã cấu hình SMTP" khi cả username và password đều không rỗng (isBlank)
        this.smtpConfigured = !username.isBlank() && !password.isBlank();
        // ✏️ MỚI: nếu có cấu hình app.mail.from thì dùng làm người gửi, không thì dùng luôn username
        this.from = fromOverride.isBlank() ? username : fromOverride;
    }

    // ✏️ MỚI: gửi mã đặt lại mật khẩu tới email người dùng (to = email nhận, validMinutes = số phút mã còn hiệu lực)
    public void sendResetCode(String to, String fullName, String code, int validMinutes) {
        // ✏️ MỚI: soạn nội dung email; "\n" là xuống dòng
        String body = "Xin chào " + fullName + ",\n\n"
                + "Mã xác nhận đặt lại mật khẩu Logistics Hub của bạn là: " + code + "\n"
                + "Mã có hiệu lực trong " + validMinutes + " phút. Không chia sẻ mã này cho bất kỳ ai.\n\n"
                + "Nếu bạn không yêu cầu đặt lại mật khẩu, hãy bỏ qua email này.";

        // ✏️ MỚI: getIfAvailable() trả về đối tượng gửi mail, hoặc null nếu app chưa có cấu hình mail
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        // ✏️ MỚI: chế độ DEV – chưa cấu hình SMTP thì KHÔNG gửi mail thật, chỉ in mã ra log server (log.warn)
        //   để lập trình viên vẫn lấy được mã và test luồng quên mật khẩu; sau đó return để thoát hàm.
        //   ({} trong log là chỗ điền giá trị theo thứ tự). Lưu ý: ở môi trường thật phải cấu hình SMTP để không lộ mã trong log.
        if (mailSender == null || !smtpConfigured) {
            log.warn("[DEV] Chưa cấu hình SMTP (MAIL_USERNAME/MAIL_PASSWORD). Mã đặt lại mật khẩu cho {}: {}", to, code);
            return;
        }

        // ✏️ MỚI: SimpleMailMessage = email dạng văn bản thuần (không HTML); gán người gửi, người nhận, tiêu đề, nội dung
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to);
        message.setSubject("[Logistics Hub] Mã xác nhận đặt lại mật khẩu");
        message.setText(body);
        // ✏️ MỚI: try/catch – gửi mail có thể lỗi (sai mật khẩu SMTP, mất mạng...). Bắt lỗi, ghi log chi tiết cho dev,
        //   rồi ném RuntimeException với thông báo thân thiện để người dùng biết và thử lại.
        try {
            mailSender.send(message); // gửi mail thật qua SMTP
        } catch (Exception e) {
            log.error("Gửi email đặt lại mật khẩu thất bại tới {}", to, e);
            throw new RuntimeException("Không gửi được email, vui lòng thử lại sau");
        }
    }
}
