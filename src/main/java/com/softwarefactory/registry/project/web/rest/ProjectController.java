package com.softwarefactory.registry.project.web.rest;

import com.softwarefactory.registry.project.model.OnCreate;
import com.softwarefactory.registry.project.model.OnUpdate;
import com.softwarefactory.registry.project.model.Project;
import com.softwarefactory.registry.project.model.ProjectPage;
import com.softwarefactory.registry.project.model.ProjectRequest;
import com.softwarefactory.registry.project.repository.ProjectRepository;
import java.net.URI;
import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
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
@RequestMapping("/api/v1/projects")
class ProjectController {

	private final ProjectRepository projects;

	ProjectController(ProjectRepository projects) {
		this.projects = projects;
	}

	@PostMapping
	ResponseEntity<Project> create(@Validated(OnCreate.class) @RequestBody ProjectRequest request) {
		Project project = projects.save(new Project(request));
		return ResponseEntity.created(URI.create("/api/v1/projects/" + project.getId())).body(project);
	}

	@GetMapping("/{id}")
	Project get(@PathVariable UUID id) {
		return projects.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
	}

	@GetMapping
	ProjectPage list(@RequestParam(defaultValue = "0") @Min(0) int page,
			@RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
		return new ProjectPage(projects.findAll(PageRequest.of(page, size, Sort.by("name"))));
	}

	@PutMapping("/{id}")
	Project update(@PathVariable UUID id, @Validated(OnUpdate.class) @RequestBody ProjectRequest request) {
		Project project = projects.findById(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "project not found"));
		project.update(request);
		return projects.saveAndFlush(project);
	}

	@DeleteMapping("/{id}")
	ResponseEntity<Void> delete(@PathVariable UUID id) {
		if (!projects.existsById(id)) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project " + id + " not found");
		}
		projects.deleteById(id);
		return ResponseEntity.noContent().build();
	}

}
