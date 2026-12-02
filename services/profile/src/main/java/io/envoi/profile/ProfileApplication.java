package io.envoi.profile;

import io.envoi.webcommon.handler.GlobalExceptionHandler;
import io.envoi.security.config.SecurityConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan("io.envoi.profile")
@EnableJpaRepositories("io.envoi.profile")
@Import({
		GlobalExceptionHandler.class,
		SecurityConfig.class
})
public class ProfileApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProfileApplication.class, args);
	}

}
