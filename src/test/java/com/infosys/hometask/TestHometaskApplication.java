package com.infosys.hometask;

import org.springframework.boot.SpringApplication;

public class TestHometaskApplication {

	public static void main(String[] args) {
		SpringApplication.from(HometaskApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
