package com.softwarefactory.registry.team;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import com.softwarefactory.registry.TestcontainersConfiguration;
import com.softwarefactory.registry.team.model.Team;
import com.softwarefactory.registry.team.model.TeamRequest;
import com.softwarefactory.registry.team.repository.TeamRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class UpdateTeamTest {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private TeamRepository teams;

	private Team existing;

	@BeforeEach
	void setUp() {
		teams.deleteAll();
		existing = teams.saveAndFlush(new Team(new TeamRequest("Platform", "C0123ABCD",
				List.of("a@example.com", "b@example.com"), "platform@example.com")));
	}

	@Test
	void replacesEveryFieldIncludingMembers() throws Exception {
		put(existing.getId(), """
				{"name": "Core", "slackId": "C999", "members": ["c@example.com"],
				 "distributionEmail": "core@example.com"}
				""")
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(existing.getId().toString()))
			.andExpect(jsonPath("$.name").value("Core"))
			.andExpect(jsonPath("$.slackId").value("C999"))
			.andExpect(jsonPath("$.members", contains("c@example.com")))
			.andExpect(jsonPath("$.distributionEmail").value("core@example.com"));

		Team stored = teams.findById(existing.getId()).orElseThrow();
		assertThat(stored.getName()).isEqualTo("Core");
		assertThat(stored.getMembers()).containsExactly("c@example.com");
	}

	@Test
	void allowsEmptyMembers() throws Exception {
		put(existing.getId(), body("Platform").replace("[\"a@example.com\"]", "[]"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.members").isEmpty());
	}

	@Test
	void keepsCreatedAtAndAdvancesUpdatedAt() throws Exception {
		Team before = teams.findById(existing.getId()).orElseThrow();

		put(existing.getId(), body("Renamed")).andExpect(status().isOk());

		Team after = teams.findById(existing.getId()).orElseThrow();
		assertThat(after.getCreatedAt()).isEqualTo(before.getCreatedAt());
		assertThat(after.getUpdatedAt()).isAfter(before.getUpdatedAt());
	}

	@Test
	void namesEachInvalidField() throws Exception {
		put(existing.getId(), "{}")
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors.name").exists())
			.andExpect(jsonPath("$.errors.slackId").exists())
			.andExpect(jsonPath("$.errors.members").exists())
			.andExpect(jsonPath("$.errors.distributionEmail").exists());
	}

	@Test
	void rejectsInvalidDistributionEmail() throws Exception {
		put(existing.getId(), body("Platform").replace("platform@example.com", "nope"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors.distributionEmail").exists());
	}

	@Test
	void returns404ForUnknownId() throws Exception {
		put(UUID.randomUUID(), body("Platform")).andExpect(status().isNotFound());
		assertThat(teams.count()).isEqualTo(1);
	}

	@Test
	void rejectsNameUsedByAnotherTeamAsConflict() throws Exception {
		teams.saveAndFlush(new Team(new TeamRequest("Other", "C1", List.of(), "o@example.com")));

		put(existing.getId(), body("Other"))
			.andExpect(status().isConflict())
			.andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE));
	}

	@Test
	void allowsKeepingOwnName() throws Exception {
		put(existing.getId(), body("Platform")).andExpect(status().isOk());
	}

	private ResultActions put(UUID id, String json) throws Exception {
		return mvc.perform(MockMvcRequestBuilders.put("/api/v1/teams/" + id)
			.contentType(MediaType.APPLICATION_JSON)
			.content(json));
	}

	private static String body(String name) {
		return """
				{"name": "%s", "slackId": "C0123ABCD", "members": ["a@example.com"],
				 "distributionEmail": "platform@example.com"}
				""".formatted(name);
	}

}
