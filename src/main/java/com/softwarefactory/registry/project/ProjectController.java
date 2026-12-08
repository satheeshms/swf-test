package com.softwarefactory.registry.project;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/v1/projects")
class ProjectController {

	private final ProjectRepository repository;

	ProjectController(ProjectRepository repository) {
		this.repository = repository;
	}

	@PostMapping
	ResponseEntity<Project> create(@Valid @RequestBody ProjectRequest request) {
		Project project = repository.saveAndFlush(new Project(request));
		var location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(project.getId()).toUri();
		return ResponseEntity.created(location).body(project);
	}

}
