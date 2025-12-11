package com.example.demo_executor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class DemoExecutorApplication {

	public static void main(String[] args) {
		SpringApplication.run(DemoExecutorApplication.class, args);
	}

}
