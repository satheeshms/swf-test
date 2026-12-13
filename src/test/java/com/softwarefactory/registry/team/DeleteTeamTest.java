package com.softwarefactory.registry.team;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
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

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class DeleteTeamTest {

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
	void deletesTeam() throws Exception {
		mvc.perform(delete("/api/v1/teams/{id}", existing.getId())).andExpect(status().isNoContent());
		assertThat(teams.existsById(existing.getId())).isFalse();
	}

	@Test
	void secondDeleteIsNotFound() throws Exception {
		mvc.perform(delete("/api/v1/teams/{id}", existing.getId())).andExpect(status().isNoContent());
		mvc.perform(delete("/api/v1/teams/{id}", existing.getId())).andExpect(status().isNotFound());
	}

	@Test
	void unknownIdIsNotFound() throws Exception {
		mvc.perform(delete("/api/v1/teams/{id}", UUID.randomUUID()))
			.andExpect(status().isNotFound())
			.andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE));
	}

}
