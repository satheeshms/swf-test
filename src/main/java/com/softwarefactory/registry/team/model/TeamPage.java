package com.softwarefactory.registry.team.model;

import java.util.List;

import org.springframework.data.domain.Page;

public record TeamPage(List<Team> items, int page, int size, long totalElements, int totalPages) {

	public TeamPage(Page<Team> page) {
		this(page.getContent(), page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
	}

}
