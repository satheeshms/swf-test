package com.softwarefactory.registry.team;

import com.softwarefactory.registry.team.model.Team;
import com.softwarefactory.registry.team.model.TeamRequest;
import com.softwarefactory.registry.team.repository.TeamRepository;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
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
class ReadTeamTest {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private TeamRepository teams;

	@BeforeEach
	void clean() {
		teams.deleteAll();
	}

	@Test
	void getsTeamById() throws Exception {
		Team team = save("Platform");
		mvc.perform(get("/api/v1/teams/{id}", team.getId()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(team.getId().toString()))
			.andExpect(jsonPath("$.name").value("Platform"))
			.andExpect(jsonPath("$.slackId").value("C0123ABCD"))
			.andExpect(jsonPath("$.members", contains("a@example.com", "b@example.com")))
			.andExpect(jsonPath("$.distributionEmail").value("platform@example.com"))
			.andExpect(jsonPath("$.createdAt").isNotEmpty())
			.andExpect(jsonPath("$.updatedAt").isNotEmpty());
	}

	@Test
	void unknownIdIsNotFound() throws Exception {
		mvc.perform(get("/api/v1/teams/{id}", UUID.randomUUID()))
			.andExpect(status().isNotFound())
			.andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE));
	}

	@Test
	void malformedIdIsBadRequest() throws Exception {
		mvc.perform(get("/api/v1/teams/not-a-uuid"))
			.andExpect(status().isBadRequest())
			.andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE));
	}

	@Test
	void listsEmptyPage() throws Exception {
		mvc.perform(get("/api/v1/teams"))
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
		mvc.perform(get("/api/v1/teams").param("size", "2"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.items[*].name", contains("a", "b")))
			.andExpect(jsonPath("$.page").value(0))
			.andExpect(jsonPath("$.size").value(2))
			.andExpect(jsonPath("$.totalElements").value(3))
			.andExpect(jsonPath("$.totalPages").value(2));
		mvc.perform(get("/api/v1/teams").param("page", "1").param("size", "2"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.items[*].name", contains("c")))
			.andExpect(jsonPath("$.page").value(1));
	}

	@Test
	void sortsByName() throws Exception {
		save("charlie");
		save("alpha");
		save("bravo");
		mvc.perform(get("/api/v1/teams"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.items[*].name", contains("alpha", "bravo", "charlie")));
	}

	@Test
	void acceptsMaxSize() throws Exception {
		mvc.perform(get("/api/v1/teams").param("size", "100"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.size").value(100));
	}

	@ParameterizedTest
	@ValueSource(strings = { "0", "101", "-1" })
	void rejectsOutOfRangeSize(String size) throws Exception {
		mvc.perform(get("/api/v1/teams").param("size", size))
			.andExpect(status().isBadRequest())
			.andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE));
	}

	@Test
	void rejectsNegativePage() throws Exception {
		mvc.perform(get("/api/v1/teams").param("page", "-1")).andExpect(status().isBadRequest());
	}

	private Team save(String name) {
		return teams.save(new Team(
				new TeamRequest(name, "C0123ABCD", List.of("a@example.com", "b@example.com"), "platform@example.com")));
	}

}
