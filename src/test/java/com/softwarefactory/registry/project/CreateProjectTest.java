package com.softwarefactory.registry.project;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.softwarefactory.registry.TestcontainersConfiguration;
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
import org.springframework.test.web.servlet.ResultActions;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class CreateProjectTest {

	@Autowired
	MockMvc mvc;

	@Autowired
	ProjectRepository repository;

	@BeforeEach
	void clean() {
		repository.deleteAll();
	}

	@Test
	void createsProject() throws Exception {
		create(body("registry", "acme/registry", "dev@acme.io", "https://linear.app/acme/project/registry", "Platform"))
			.andExpect(status().isCreated())
			.andExpect(header().string("Location", matchesPattern(".*/api/v1/projects/[0-9a-f-]{36}")))
			.andExpect(jsonPath("$.id", notNullValue()))
			.andExpect(jsonPath("$.name").value("registry"))
			.andExpect(jsonPath("$.githubRepo").value("acme/registry"))
			.andExpect(jsonPath("$.ownerEmail").value("dev@acme.io"))
			.andExpect(jsonPath("$.linearProjectUrl").value("https://linear.app/acme/project/registry"))
			.andExpect(jsonPath("$.teamName").value("Platform"))
			.andExpect(jsonPath("$.createdAt", notNullValue()))
			.andExpect(jsonPath("$.updatedAt", notNullValue()));
		assertThat(repository.count()).isEqualTo(1);
	}

	@Test
	void ignoresClientSuppliedId() throws Exception {
		String id = "00000000-0000-0000-0000-000000000001";
		create("""
				{"id":"%s","name":"a","githubRepo":"acme/a","ownerEmail":"a@acme.io","linearProjectUrl":"https://linear.app/x","teamName":"t"}
				""".formatted(id))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(org.hamcrest.Matchers.not(id)));
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"{\"githubRepo\":\"acme/a\",\"ownerEmail\":\"a@acme.io\",\"linearProjectUrl\":\"https://linear.app/x\",\"teamName\":\"t\"}",
			"{\"name\":\"a\",\"githubRepo\":\"not-a-repo\",\"ownerEmail\":\"a@acme.io\",\"linearProjectUrl\":\"https://linear.app/x\",\"teamName\":\"t\"}",
			"{\"name\":\"a\",\"githubRepo\":\"acme/a\",\"ownerEmail\":\"nope\",\"linearProjectUrl\":\"https://linear.app/x\",\"teamName\":\"t\"}",
			"{\"name\":\"a\",\"githubRepo\":\"acme/a\",\"ownerEmail\":\"a@acme.io\",\"linearProjectUrl\":\"http://linear.app/x\",\"teamName\":\"t\"}",
			"{\"name\":\"a\",\"githubRepo\":\"acme/a\",\"ownerEmail\":\"a@acme.io\",\"linearProjectUrl\":\"https://linear.app/x\",\"teamName\":\"\"}",
			"not json" })
	void rejectsInvalidInputAsProblem(String json) throws Exception {
		create(json)
			.andExpect(status().isBadRequest())
			.andExpect(header().string("Content-Type", "application/problem+json"))
			.andExpect(jsonPath("$.status").value(400));
		assertThat(repository.count()).isZero();
	}

	@Test
	void rejectsNameLongerThan100() throws Exception {
		create(body("x".repeat(101), "acme/a", "a@acme.io", "https://linear.app/x", "t")).andExpect(status().isBadRequest());
	}

	@Test
	void namesEachInvalidField() throws Exception {
		create(body("", "bad", "bad", "bad", "t"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors.name", notNullValue()))
			.andExpect(jsonPath("$.errors.githubRepo").value("must be in owner/repo format"))
			.andExpect(jsonPath("$.errors.ownerEmail", notNullValue()))
			.andExpect(jsonPath("$.errors.linearProjectUrl").value("must be an https://linear.app/ URL"))
			.andExpect(jsonPath("$.errors.teamName").doesNotExist());
	}

	@Test
	void rejectsDuplicateNameAsConflict() throws Exception {
		create(body("dup", "acme/one", "a@acme.io", "https://linear.app/x", "t")).andExpect(status().isCreated());
		create(body("dup", "acme/two", "a@acme.io", "https://linear.app/x", "t"))
			.andExpect(status().isConflict())
			.andExpect(header().string("Content-Type", "application/problem+json"))
			.andExpect(jsonPath("$.status").value(409));
	}

	@Test
	void rejectsDuplicateGithubRepoAsConflict() throws Exception {
		create(body("one", "acme/dup", "a@acme.io", "https://linear.app/x", "t")).andExpect(status().isCreated());
		create(body("two", "acme/dup", "a@acme.io", "https://linear.app/x", "t")).andExpect(status().isConflict());
	}

	private ResultActions create(String json) throws Exception {
		return mvc.perform(post("/api/v1/projects").contentType(MediaType.APPLICATION_JSON).content(json));
	}

	private static String body(String name, String repo, String email, String linearUrl, String team) {
		return """
				{"name":"%s","githubRepo":"%s","ownerEmail":"%s","linearProjectUrl":"%s","teamName":"%s"}
				""".formatted(name, repo, email, linearUrl, team);
	}

}
