package com.softwarefactory.registry.project;

import java.net.URI;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/projects")
class ProjectController {

	private final ProjectRepository projects;

	ProjectController(ProjectRepository projects) {
		this.projects = projects;
	}

	@PostMapping
	ResponseEntity<Project> create(@Valid @RequestBody ProjectRequest request) {
		Project project = projects.save(new Project(request));
		return ResponseEntity.created(URI.create("/api/v1/projects/" + project.getId())).body(project);
	}

}
