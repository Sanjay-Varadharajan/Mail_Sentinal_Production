package com.mail_sentinal.mail_sentinal_backend;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableJpaAuditing
@EnableScheduling
@EnableAsync
public class MailSentinalBackendApplication {
	public static void main(String[] args) {
		Dotenv dotenv = Dotenv.configure()
				.directory("C:/mail_sentinal/mail_sentinal_backend")
				.ignoreIfMissing()
				.load();

		dotenv.entries().forEach(e ->
				System.setProperty(e.getKey(), e.getValue())
		);

		System.out.println("GOOGLE_CLIENT_ID = " + System.getProperty("GOOGLE_CLIENT_ID"));

		SpringApplication.run(MailSentinalBackendApplication.class, args);
	}
}