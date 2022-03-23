package edu.utah.uauthorbot;

import edu.utah.uauthorbot.model.Chatbot;
import edu.utah.uauthorbot.repository.ChatbotRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.stream.Stream;

@SpringBootApplication
public class UauthorbotApplication {

	public static void main(String[] args) {
		SpringApplication.run(UauthorbotApplication.class, args);
	}

}
