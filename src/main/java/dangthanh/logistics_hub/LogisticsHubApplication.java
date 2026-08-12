package dangthanh.logistics_hub;

import dangthanh.logistics_hub.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class LogisticsHubApplication {

	public static void main(String[] args) {
		SpringApplication.run(LogisticsHubApplication.class, args);
	}
	@Bean
	public CommandLineRunner testDatabaseConnection(UserRepository userRepository) {
		return args -> {
			System.out.println("==============================================");
			System.out.println("BẮT ĐẦU KIỂM TRA LẤY DỮ LIỆU TỪ SQL SERVER");

			// Gọi "người thủ kho" lôi tất cả dữ liệu (findAll) và in ra màn hình
			userRepository.findAll().forEach(user -> {
				System.out.println("Tài khoản: " + user.getUsername()
						+ " | Vai trò: " + user.getRole()
						+ " | Trạng thái: " + user.getStatus());
			});

			System.out.println("KẾT THÚC KIỂM TRA");
			System.out.println("==============================================");
		};
	}
}
