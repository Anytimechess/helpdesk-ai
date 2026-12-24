package com.helpdeskai;

import org.springframework.boot.SpringApplication;

public class TestHelpdeskAiApplication {

	public static void main(String[] args) {
		SpringApplication.from(HelpdeskAiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
