package com.turathna.publishing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PublishingModerationServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(PublishingModerationServiceApplication.class, args);
	}

}
