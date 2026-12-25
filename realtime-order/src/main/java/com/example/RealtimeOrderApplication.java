package com.example;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RealtimeOrderApplication {
// kafka bank project integrated with angular
	public static void main(String[] args) {
		SpringApplication.run(RealtimeOrderApplication.class, args);
	}

}
