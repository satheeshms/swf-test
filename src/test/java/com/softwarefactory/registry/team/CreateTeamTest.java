package com.softwarefactory.registry.team;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.softwarefactory.registry.TestcontainersConfiguration;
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

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class CreateTeamTest {

	private static final String CLIENT_ID = "00000000-0000-0000-0000-000000000001";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private TeamRepository teams;

	@BeforeEach
	void clean() {
		teams.deleteAll();
	}

	@Test
	void createsTeam() throws Exception {
		send(body("Platform"))
			.andExpect(status().isCreated())
			.andExpect(header().string("Location", matchesPattern("/api/v1/teams/[0-9a-f-]{36}")))
			.andExpect(jsonPath("$.id").isNotEmpty())
			.andExpect(jsonPath("$.name").value("Platform"))
			.andExpect(jsonPath("$.slackId").value("C0123ABCD"))
			.andExpect(jsonPath("$.members", contains("a@example.com", "b@example.com")))
			.andExpect(jsonPath("$.distributionEmail").value("platform@example.com"))
			.andExpect(jsonPath("$.createdAt").isNotEmpty())
			.andExpect(jsonPath("$.updatedAt").isNotEmpty());
	}

	@Test
	void allowsNoMembers() throws Exception {
		send(body("Platform").replace("[\"a@example.com\", \"b@example.com\"]", "[]"))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.members").isEmpty());
	}

	@Test
	void ignoresClientSuppliedServerFields() throws Exception {
		send(body("Platform").replaceFirst("\\{", "{\"id\": \"" + CLIENT_ID + "\", \"createdAt\": \"2000-01-01T00:00:00Z\","))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.id").value(not(CLIENT_ID)))
			.andExpect(jsonPath("$.createdAt").value(not("2000-01-01T00:00:00Z")));
	}

	@Test
	void namesEachInvalidField() throws Exception {
		send("{}")
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors.name").exists())
			.andExpect(jsonPath("$.errors.slackId").exists())
			.andExpect(jsonPath("$.errors.members").exists())
			.andExpect(jsonPath("$.errors.distributionEmail").exists());
	}

	@Test
	void rejectsInvalidDistributionEmail() throws Exception {
		send(body("Platform").replace("platform@example.com", "nope"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors.distributionEmail").exists());
	}

	@Test
	void rejectsInvalidMemberEmail() throws Exception {
		send(body("Platform").replace("b@example.com", "nope"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors['members[1]']").exists());
	}

	@Test
	void rejectsNameLongerThan100() throws Exception {
		send(body("x".repeat(101)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors.name").exists());
	}

	@Test
	void rejectsDuplicateNameAsConflict() throws Exception {
		send(body("Platform")).andExpect(status().isCreated());
		send(body("Platform"))
			.andExpect(status().isConflict())
			.andExpect(header().string("Content-Type", MediaType.APPLICATION_PROBLEM_JSON_VALUE));
	}

	private ResultActions send(String json) throws Exception {
		return mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/v1/teams").contentType(MediaType.APPLICATION_JSON).content(json));
	}

	private static String body(String name) {
		return """
				{"name": "%s", "slackId": "C0123ABCD", "members": ["a@example.com", "b@example.com"],
				 "distributionEmail": "platform@example.com"}
				""".formatted(name);
	}

}
