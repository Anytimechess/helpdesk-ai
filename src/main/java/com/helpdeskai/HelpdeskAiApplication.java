package com.helpdeskai;

import java.util.TimeZone;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class HelpdeskAiApplication {

	static {
		// Normalize JVM timezone to UTC so PostgreSQL never rejects legacy aliases like Asia/Calcutta
		TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
	}

	public static void main(String[] args) {
		SpringApplication.run(HelpdeskAiApplication.class, args);
	}

}
