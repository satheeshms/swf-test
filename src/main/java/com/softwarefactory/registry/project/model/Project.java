package com.softwarefactory.registry.project.model;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
public class Project {

	@Id
	@GeneratedValue
	private UUID id;

	private String name;

	private String githubRepo;

	private String ownerEmail;

	private String linearProjectUrl;

	private String teamName;

	@Column(name = "created_by_email_id")
	private String createdBy;

	@Column(name = "updated_by_email_id")
	private String updatedBy;

	@CreationTimestamp
	private Instant createdAt;

	@UpdateTimestamp
	private Instant updatedAt;

	protected Project() {
	}

	public Project(ProjectRequest request) {
		this.name = request.name();
		this.githubRepo = request.githubRepo();
		this.ownerEmail = request.ownerEmail();
		this.linearProjectUrl = request.linearProjectUrl();
		this.teamName = request.teamName();
		this.createdBy = request.createdBy();
	}

	public void update(ProjectRequest request) {
		this.name = request.name();
		this.githubRepo = request.githubRepo();
		this.ownerEmail = request.ownerEmail();
		this.linearProjectUrl = request.linearProjectUrl();
		this.teamName = request.teamName();
		this.updatedBy = request.updatedBy();
		// Marks the entity dirty so an identical PUT still writes and gets a new updatedAt.
		this.updatedAt = Instant.now();
	}

	public UUID getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getGithubRepo() {
		return githubRepo;
	}

	public String getOwnerEmail() {
		return ownerEmail;
	}

	public String getLinearProjectUrl() {
		return linearProjectUrl;
	}

	public String getTeamName() {
		return teamName;
	}

	public String getCreatedBy() {
		return createdBy;
	}

	public String getUpdatedBy() {
		return updatedBy;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

}
