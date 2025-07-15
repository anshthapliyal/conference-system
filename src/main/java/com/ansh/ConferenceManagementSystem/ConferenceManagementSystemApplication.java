package com.ansh.ConferenceManagementSystem;

import com.ansh.ConferenceManagementSystem.config.DotenvConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class ConferenceManagementSystemApplication {

	public static void main(String[] args) {
		DotenvConfig.loadEnv();
		SpringApplication.run(ConferenceManagementSystemApplication.class, args);
	}

}
