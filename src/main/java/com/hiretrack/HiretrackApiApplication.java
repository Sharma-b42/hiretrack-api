package com.hiretrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class HiretrackApiApplication {
	public static void main(String[] args) {
		SpringApplication.run(HiretrackApiApplication.class, args);
	}
}