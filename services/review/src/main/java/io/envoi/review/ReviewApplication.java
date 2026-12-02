package io.envoi.review;

import io.envoi.replica.config.FlywayConfig;
import io.envoi.replica.mediagroup.config.MediaGroupReplicaConfig;
import io.envoi.replica.mediaitem.config.MediaItemReplicaConfig;
import io.envoi.replica.profile.config.ProfileReplicaConfig;
import io.envoi.security.config.SecurityConfig;
import io.envoi.webcommon.handler.GlobalExceptionHandler;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan("io.envoi.review")
@EnableJpaRepositories("io.envoi.review")
@Import({
		FlywayConfig.class,
		MediaItemReplicaConfig.class,
		MediaGroupReplicaConfig.class,
		ProfileReplicaConfig.class,
		GlobalExceptionHandler.class,
		SecurityConfig.class
})
public class ReviewApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReviewApplication.class, args);
	}

}
