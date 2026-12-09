package com.softwarefactory.registry.team.web.rest;

import java.net.URI;

import com.softwarefactory.registry.team.model.Team;
import com.softwarefactory.registry.team.model.TeamRequest;
import com.softwarefactory.registry.team.repository.TeamRepository;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/teams")
class TeamController {

	private final TeamRepository teams;

	TeamController(TeamRepository teams) {
		this.teams = teams;
	}

	@PostMapping
	ResponseEntity<Team> create(@Valid @RequestBody TeamRequest request) {
		Team team;
		try {
			team = teams.saveAndFlush(new Team(request));
		}
		catch (DataIntegrityViolationException ex) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "team name is already taken");
		}
		return ResponseEntity.created(URI.create("/api/v1/teams/" + team.getId())).body(team);
	}

}
