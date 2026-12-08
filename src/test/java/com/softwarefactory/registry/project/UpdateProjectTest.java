package com.softwarefactory.registry.project;

import com.softwarefactory.registry.project.model.Project;
import com.softwarefactory.registry.project.model.ProjectRequest;
import com.softwarefactory.registry.project.repository.ProjectRepository;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.softwarefactory.registry.TestcontainersConfiguration;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class UpdateProjectTest {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private ProjectRepository projects;

	private Project existing;

	@BeforeEach
	void setUp() {
		projects.deleteAll();
		existing = projects.saveAndFlush(new Project(request("registry", "acme/registry")));
	}

	@Test
	void updatesEveryEditableField() throws Exception {
		put(existing.getId(), """
				{"name": "renamed", "githubRepo": "acme/renamed", "ownerEmail": "new@example.com",
				 "linearProjectUrl": "https://linear.app/acme/project/renamed", "teamName": "Core",
				 "updatedBy": "editor@example.com"}
				""")
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(existing.getId().toString()))
			.andExpect(jsonPath("$.name").value("renamed"))
			.andExpect(jsonPath("$.githubRepo").value("acme/renamed"))
			.andExpect(jsonPath("$.ownerEmail").value("new@example.com"))
			.andExpect(jsonPath("$.linearProjectUrl").value("https://linear.app/acme/project/renamed"))
			.andExpect(jsonPath("$.teamName").value("Core"))
			.andExpect(jsonPath("$.updatedBy").value("editor@example.com"));

		Project stored = projects.findById(existing.getId()).orElseThrow();
		assertThat(stored.getName()).isEqualTo("renamed");
		assertThat(stored.getTeamName()).isEqualTo("Core");
		assertThat(stored.getUpdatedBy()).isEqualTo("editor@example.com");
	}

	@Test
	void changesUpdatedAtButNotCreatedAt() throws Exception {
		Project before = projects.findById(existing.getId()).orElseThrow();

		put(existing.getId(), body("renamed", "acme/registry")).andExpect(status().isOk());

		Project after = projects.findById(existing.getId()).orElseThrow();
		assertThat(after.getCreatedAt()).isEqualTo(before.getCreatedAt());
		assertThat(after.getUpdatedAt()).isAfter(before.getUpdatedAt());
	}

	@Test
	void ignoresClientSuppliedServerFields() throws Exception {
		Project before = projects.findById(existing.getId()).orElseThrow();
		String otherId = UUID.randomUUID().toString();
		String json = body("registry", "acme/registry").replaceFirst("\\{", """
				{"id": "%s", "createdAt": "2000-01-01T00:00:00Z", "updatedAt": "2000-01-01T00:00:00Z",
				""".formatted(otherId));

		put(existing.getId(), json)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(existing.getId().toString()))
			.andExpect(jsonPath("$.updatedAt").value(not("2000-01-01T00:00:00Z")));

		assertThat(projects.findById(existing.getId()).orElseThrow().getCreatedAt()).isEqualTo(before.getCreatedAt());
		assertThat(projects.count()).isEqualTo(1);
	}

	@ParameterizedTest(name = "{0} = [{1}]")
	@CsvSource(delimiter = '|', nullValues = "NULL", value = {
			"name             | NULL",
			"name             | ''",
			"githubRepo       | acme",
			"ownerEmail       | not-an-email",
			"linearProjectUrl | https://example.com/acme",
			"teamName         | NULL",
			"updatedBy        | NULL",
			"updatedBy        | not-an-email" })
	void rejectsInvalidField(String field, String value) throws Exception {
		String json = body("registry", "acme/registry").replaceFirst(
				"\"" + field + "\": \"[^\"]*\"",
				"\"" + field + "\": " + (value == null ? "null" : "\"" + value + "\""));
		put(existing.getId(), json)
			.andExpect(status().isBadRequest())
			.andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE))
			.andExpect(jsonPath("$.errors." + field).exists());
	}

	@Test
	void returns404ForUnknownId() throws Exception {
		put(UUID.randomUUID(), body("registry", "acme/registry"))
			.andExpect(status().isNotFound())
			.andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE));
	}

	@Test
	void rejectsNameOfAnotherProjectAsConflict() throws Exception {
		projects.saveAndFlush(new Project(request("other", "acme/other")));
		put(existing.getId(), body("other", "acme/registry"))
			.andExpect(status().isConflict())
			.andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE));
	}

	@Test
	void rejectsGithubRepoOfAnotherProjectAsConflict() throws Exception {
		projects.saveAndFlush(new Project(request("other", "acme/other")));
		put(existing.getId(), body("registry", "acme/other"))
			.andExpect(status().isConflict())
			.andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE));
	}

	@Test
	void allowsKeepingOwnNameAndRepo() throws Exception {
		put(existing.getId(), body("registry", "acme/registry"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name").value("registry"))
			.andExpect(jsonPath("$.githubRepo").value("acme/registry"));
	}

	private ResultActions put(UUID id, String json) throws Exception {
		return mvc.perform(
				org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/v1/projects/" + id)
					.contentType(MediaType.APPLICATION_JSON)
					.content(json));
	}

	private static ProjectRequest request(String name, String githubRepo) {
		return new ProjectRequest(name, githubRepo, "owner@example.com",
				"https://linear.app/acme/project/registry", "Platform", "creator@example.com", null);
	}

	private static String body(String name, String githubRepo) {
		return """
				{"name": "%s", "githubRepo": "%s", "ownerEmail": "owner@example.com",
				 "linearProjectUrl": "https://linear.app/acme/project/registry", "teamName": "Platform",
				 "updatedBy": "editor@example.com"}
				""".formatted(name, githubRepo);
	}

}
