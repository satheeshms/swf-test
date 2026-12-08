package com.softwarefactory.registry.project;

import com.softwarefactory.registry.project.repository.ProjectRepository;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.softwarefactory.registry.TestcontainersConfiguration;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class DeleteProjectTest {

	private static final String BODY = """
			{"name": "registry", "githubRepo": "acme/registry", "ownerEmail": "owner@example.com",
			 "linearProjectUrl": "https://linear.app/acme/project/registry", "teamName": "Platform",
			 "createdBy": "creator@example.com"}
			""";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private ProjectRepository projects;

	@BeforeEach
	void clean() {
		projects.deleteAll();
	}

	@Test
	void deletesProject() throws Exception {
		UUID id = create();
		mvc.perform(delete("/api/v1/projects/{id}", id)).andExpect(status().isNoContent());
		assertThat(projects.existsById(id)).isFalse();
	}

	@Test
	void secondDeleteIsNotFound() throws Exception {
		UUID id = create();
		mvc.perform(delete("/api/v1/projects/{id}", id)).andExpect(status().isNoContent());
		mvc.perform(delete("/api/v1/projects/{id}", id)).andExpect(status().isNotFound());
	}

	@Test
	void unknownIdIsNotFound() throws Exception {
		mvc.perform(delete("/api/v1/projects/{id}", UUID.randomUUID()))
			.andExpect(status().isNotFound())
			.andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE));
	}

	@Test
	void deletedNameAndRepoCanBeReused() throws Exception {
		UUID id = create();
		mvc.perform(delete("/api/v1/projects/{id}", id)).andExpect(status().isNoContent());
		create();
		assertThat(projects.count()).isEqualTo(1);
	}

	private UUID create() throws Exception {
		String location = mvc.perform(post("/api/v1/projects").contentType(MediaType.APPLICATION_JSON).content(BODY))
			.andExpect(status().isCreated())
			.andReturn()
			.getResponse()
			.getHeader("Location");
		return UUID.fromString(location.substring(location.lastIndexOf('/') + 1));
	}

}
