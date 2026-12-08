package com.softwarefactory.registry.project;

import java.util.List;

import org.springframework.data.domain.Page;

record ProjectPage(List<Project> items, int page, int size, long totalElements, int totalPages) {

	ProjectPage(Page<Project> page) {
		this(page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
	}

}
