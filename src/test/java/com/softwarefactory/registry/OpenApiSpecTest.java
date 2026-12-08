package com.softwarefactory.registry;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class OpenApiSpecTest {

	@Autowired
	private MockMvc mvc;

	@Test
	void servesOpenApiYaml() throws Exception {
		String body = mvc.perform(get("/openapi.yaml"))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString();
		assertThat(body).contains("openapi: 3.0.3")
			.contains("/api/v1/projects:")
			.contains("/api/v1/projects/{id}:")
			.contains("createdBy:")
			.contains("updatedBy:");
	}

}
