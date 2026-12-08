package com.softwarefactory.registry.project.model;

import java.util.List;

import org.springframework.data.domain.Page;

public record ProjectPage(List<Project> items, int page, int size, long totalElements, int totalPages) {

	public ProjectPage(Page<Project> page) {
		this(page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
	}

}
