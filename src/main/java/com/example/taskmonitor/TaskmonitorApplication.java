package com.example.taskmonitor;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class TaskmonitorApplication {

	public static void main(String[] args) {
		SpringApplication.run(TaskmonitorApplication.class, args);
	}

//	@Bean
//	CommandLineRunner runner () {
//		return args -> {
//			System.out.println("hello dhrey");
//		};
//	}

}
