package edu.utah.uauthorbot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories("edu.utah.uauthorbot.repository")
public class UauthorbotApplication {

	public static void main(String[] args) {
		SpringApplication.run(UauthorbotApplication.class, args);
	}

}
