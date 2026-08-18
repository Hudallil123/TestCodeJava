package com.example.TestCode;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class TestCodeApplication {

	public static void main(String[] args) {
		SpringApplication.run(TestCodeApplication.class, args);
	}

}
