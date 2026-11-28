package com.apex.beanbank;

import org.springframework.boot.SpringApplication;

public class TestBeanbankApplication {

	public static void main(String[] args) {
		SpringApplication.from(BeanbankApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
