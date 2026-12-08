package com.softwarefactory.registry;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class ProjectRegistryApplicationTests {

	@Test
	void contextLoads() {
	}

}
