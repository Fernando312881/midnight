package com.midnighthub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class MidnightHubApplication {

	public static void main(String[] args) {
		SpringApplication.run(MidnightHubApplication.class, args);
	}
}
