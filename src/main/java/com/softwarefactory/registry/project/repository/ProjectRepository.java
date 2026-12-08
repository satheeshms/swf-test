package com.softwarefactory.registry.project.repository;

import com.softwarefactory.registry.project.model.Project;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, UUID> {
}
