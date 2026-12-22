package com.shitly.shit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class ShitApplication {

	public static void main(String[] args) {
		SpringApplication.run(ShitApplication.class, args);
	}

}
