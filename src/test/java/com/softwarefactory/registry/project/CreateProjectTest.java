package com.softwarefactory.registry.project;

import com.softwarefactory.registry.project.repository.ProjectRepository;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
class CreateProjectTest {

	private static final String CLIENT_ID = "00000000-0000-0000-0000-000000000001";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private ProjectRepository projects;

	@BeforeEach
	void clean() {
		projects.deleteAll();
	}

	@Test
	void createsProject() throws Exception {
		post(body("registry", "acme/registry"))
			.andExpect(status().isCreated())
			.andExpect(header().string("Location", matchesPattern("/api/v1/projects/[0-9a-f-]{36}")))
			.andExpect(jsonPath("$.id").isNotEmpty())
			.andExpect(jsonPath("$.name").value("registry"))
			.andExpect(jsonPath("$.githubRepo").value("acme/registry"))
			.andExpect(jsonPath("$.ownerEmail").value("owner@example.com"))
			.andExpect(jsonPath("$.linearProjectUrl").value("https://linear.app/acme/project/registry"))
			.andExpect(jsonPath("$.teamName").value("Platform"))
			.andExpect(jsonPath("$.createdBy").value("creator@example.com"))
			.andExpect(jsonPath("$.createdAt").isNotEmpty())
			.andExpect(jsonPath("$.updatedAt").isNotEmpty());
	}

	@Test
	void rejectsMissingCreatedBy() throws Exception {
		expectInvalid(body("registry", "acme/registry").replace("\"createdBy\": \"creator@example.com\"", "\"x\": 1"), "createdBy");
	}

	@Test
	void rejectsInvalidCreatedByEmail() throws Exception {
		expectInvalid(body("registry", "acme/registry").replace("creator@example.com", "nope"), "createdBy");
	}

	@Test
	void updateKeepsCreatedBy() throws Exception {
		String location = post(body("registry", "acme/registry")).andReturn().getResponse().getHeader("Location");
		mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put(location)
				.contentType(MediaType.APPLICATION_JSON)
				.content(body("registry", "acme/registry").replace("creator@example.com", "other@example.com")
					.replace("}", ", \"updatedBy\": \"editor@example.com\"}")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.createdBy").value("creator@example.com"))
			.andExpect(jsonPath("$.updatedBy").value("editor@example.com"));
	}

	@Test
	void createIgnoresUpdatedBy() throws Exception {
		post(body("registry", "acme/registry").replace("}", ", \"updatedBy\": \"editor@example.com\"}"))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.updatedBy").doesNotExist());
	}

	@Test
	void ignoresClientSuppliedServerFields() throws Exception {
		String json = body("registry", "acme/registry").replaceFirst("\\{", """
				{"id": "%s", "createdAt": "2000-01-01T00:00:00Z", "updatedAt": "2000-01-01T00:00:00Z",
				""".formatted(CLIENT_ID));
		post(json)
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(not(CLIENT_ID)))
			.andExpect(jsonPath("$.createdAt").value(not("2000-01-01T00:00:00Z")))
			.andExpect(jsonPath("$.updatedAt").value(not("2000-01-01T00:00:00Z")));
	}

	@ParameterizedTest(name = "{0} = [{1}]")
	@CsvSource(delimiter = '|', nullValues = "NULL", value = {
			"name             | NULL",
			"name             | ''",
			"githubRepo       | NULL",
			"githubRepo       | acme",
			"githubRepo       | acme/registry/extra",
			"ownerEmail       | NULL",
			"ownerEmail       | not-an-email",
			"linearProjectUrl | NULL",
			"linearProjectUrl | http://linear.app/acme",
			"linearProjectUrl | https://example.com/acme",
			"teamName         | NULL",
			"teamName         | ''" })
	void rejectsInvalidField(String field, String value) throws Exception {
		String json = body("registry", "acme/registry").replaceFirst(
				"\"" + field + "\": \"[^\"]*\"",
				"\"" + field + "\": " + (value == null ? "null" : "\"" + value + "\""));
		expectInvalid(json, field);
	}

	@Test
	void rejectsNameLongerThan100() throws Exception {
		expectInvalid(body("x".repeat(101), "acme/registry"), "name");
	}

	@Test
	void rejectsTeamNameLongerThan100() throws Exception {
		expectInvalid(body("registry", "acme/registry").replace("Platform", "x".repeat(101)), "teamName");
	}

	@Test
	void namesEachInvalidField() throws Exception {
		post("{}")
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors.name").exists())
			.andExpect(jsonPath("$.errors.githubRepo").exists())
			.andExpect(jsonPath("$.errors.ownerEmail").exists())
			.andExpect(jsonPath("$.errors.linearProjectUrl").exists())
			.andExpect(jsonPath("$.errors.teamName").exists());
	}

	@Test
	void rejectsDuplicateNameAsConflict() throws Exception {
		post(body("registry", "acme/registry")).andExpect(status().isCreated());
		post(body("registry", "acme/other"))
			.andExpect(status().isConflict())
			.andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE));
	}

	@Test
	void rejectsDuplicateGithubRepoAsConflict() throws Exception {
		post(body("registry", "acme/registry")).andExpect(status().isCreated());
		post(body("other", "acme/registry"))
			.andExpect(status().isConflict())
			.andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE));
	}

	private void expectInvalid(String json, String field) throws Exception {
		post(json)
			.andExpect(status().isBadRequest())
			.andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE))
			.andExpect(jsonPath("$.errors" + (field.startsWith("[") ? field : "." + field)).exists());
	}

	private ResultActions post(String json) throws Exception {
		return mvc.perform(
				org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/v1/projects")
					.contentType(MediaType.APPLICATION_JSON)
					.content(json));
	}

	private static String body(String name, String githubRepo) {
		return """
				{"name": "%s", "githubRepo": "%s", "ownerEmail": "owner@example.com",
				 "linearProjectUrl": "https://linear.app/acme/project/registry", "teamName": "Platform",
				 "createdBy": "creator@example.com"}
				""".formatted(name, githubRepo);
	}

}
