package com.softwarefactory.registry.team.web.rest;

import java.net.URI;
import java.util.UUID;

import com.softwarefactory.registry.team.model.Team;
import com.softwarefactory.registry.team.model.TeamPage;
import com.softwarefactory.registry.team.model.TeamRequest;
import com.softwarefactory.registry.team.repository.TeamRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

	@GetMapping("/{id}")
	Team get(@PathVariable UUID id) {
		return teams.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	@PutMapping("/{id}")
	Team update(@PathVariable UUID id, @Valid @RequestBody TeamRequest request) {
		Team team = teams.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "team not found"));
		team.update(request);
		try {
			return teams.saveAndFlush(team);
		}
		catch (DataIntegrityViolationException ex) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "team name is already taken");
		}
	}

	@DeleteMapping("/{id}")
	ResponseEntity<Void> delete(@PathVariable UUID id) {
		if (!teams.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "team not found");
		}
		teams.deleteById(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping
	TeamPage list(@RequestParam(defaultValue = "0") @Min(0) int page,
			@RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
		return new TeamPage(teams.findAll(PageRequest.of(page, size, Sort.by("name"))));
	}

}
