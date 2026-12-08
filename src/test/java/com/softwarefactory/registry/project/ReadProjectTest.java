package com.softwarefactory.registry.project;

import com.softwarefactory.registry.project.model.Project;
import com.softwarefactory.registry.project.model.ProjectRequest;
import com.softwarefactory.registry.project.repository.ProjectRepository;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
class ReadProjectTest {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private ProjectRepository projects;

	@BeforeEach
	void clean() {
		projects.deleteAll();
	}

	@Test
	void getsProjectById() throws Exception {
		Project project = save("registry");
		mvc.perform(get("/api/v1/projects/{id}", project.getId()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(project.getId().toString()))
			.andExpect(jsonPath("$.name").value("registry"))
			.andExpect(jsonPath("$.githubRepo").value("acme/registry"))
			.andExpect(jsonPath("$.ownerEmail").value("owner@example.com"))
			.andExpect(jsonPath("$.linearProjectUrl").value("https://linear.app/acme/project/registry"))
			.andExpect(jsonPath("$.teamName").value("Platform"))
			.andExpect(jsonPath("$.createdAt").isNotEmpty())
			.andExpect(jsonPath("$.updatedAt").isNotEmpty());
	}

	@Test
	void unknownIdIsNotFound() throws Exception {
		mvc.perform(get("/api/v1/projects/{id}", UUID.randomUUID()))
			.andExpect(status().isNotFound())
			.andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE));
	}

	@Test
	void malformedIdIsBadRequest() throws Exception {
		mvc.perform(get("/api/v1/projects/not-a-uuid"))
			.andExpect(status().isBadRequest())
			.andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE));
	}

	@Test
	void listsEmptyPage() throws Exception {
		mvc.perform(get("/api/v1/projects"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.items").isEmpty())
			.andExpect(jsonPath("$.page").value(0))
			.andExpect(jsonPath("$.size").value(20))
			.andExpect(jsonPath("$.totalElements").value(0))
			.andExpect(jsonPath("$.totalPages").value(0));
	}

	@Test
	void pagesAcrossMoreThanOnePage() throws Exception {
		save("a");
		save("b");
		save("c");
		mvc.perform(get("/api/v1/projects").param("size", "2"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.items[*].name", contains("a", "b")))
			.andExpect(jsonPath("$.page").value(0))
			.andExpect(jsonPath("$.size").value(2))
			.andExpect(jsonPath("$.totalElements").value(3))
			.andExpect(jsonPath("$.totalPages").value(2));
		mvc.perform(get("/api/v1/projects").param("page", "1").param("size", "2"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.items[*].name", contains("c")))
			.andExpect(jsonPath("$.page").value(1));
	}

	@Test
	void sortsByName() throws Exception {
		save("charlie");
		save("alpha");
		save("bravo");
		mvc.perform(get("/api/v1/projects"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.items[*].name", contains("alpha", "bravo", "charlie")));
	}

	@Test
	void acceptsMaxSize() throws Exception {
		mvc.perform(get("/api/v1/projects").param("size", "100"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.size").value(100));
	}

	@ParameterizedTest
	@ValueSource(strings = { "0", "101", "-1" })
	void rejectsOutOfRangeSize(String size) throws Exception {
		mvc.perform(get("/api/v1/projects").param("size", size))
			.andExpect(status().isBadRequest())
			.andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE));
	}

	@Test
	void rejectsNegativePage() throws Exception {
		mvc.perform(get("/api/v1/projects").param("page", "-1")).andExpect(status().isBadRequest());
	}

	private Project save(String name) {
		return projects.save(new Project(new ProjectRequest(name, "acme/" + name, "owner@example.com",
				"https://linear.app/acme/project/registry", "Platform", "creator@example.com", null)));
	}

}
