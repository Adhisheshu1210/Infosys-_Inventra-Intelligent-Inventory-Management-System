package com.inventra.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class InventraAuthApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventraAuthApplication.class, args);
	}
}