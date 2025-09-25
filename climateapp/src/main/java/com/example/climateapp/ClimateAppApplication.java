package com.example.climateapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ClimateAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(ClimateAppApplication.class, args);
	}

}
