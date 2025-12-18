package com.example.InvestCS;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class InvestCsApplication {

	public static void main(String[] args) {
		SpringApplication.run(InvestCsApplication.class, args);
	}

}

