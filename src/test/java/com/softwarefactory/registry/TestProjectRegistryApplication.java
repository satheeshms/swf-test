package com.softwarefactory.registry;

import org.springframework.boot.SpringApplication;

public class TestProjectRegistryApplication {

	public static void main(String[] args) {
		SpringApplication.from(ProjectRegistryApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
