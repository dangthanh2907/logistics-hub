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
}
