package com.softwarefactory.registry.team.model;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
public class Team {

	@Id
	@GeneratedValue
	private UUID id;

	private String name;

	private String slackId;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "team_member", joinColumns = @JoinColumn(name = "team_id"))
	@Column(name = "email")
	private Set<String> members = new LinkedHashSet<>();

	private String distributionEmail;

	@CreationTimestamp
	private Instant createdAt;

	@UpdateTimestamp
	private Instant updatedAt;

	protected Team() {
	}

	public Team(TeamRequest request) {
		this.name = request.name();
		this.slackId = request.slackId();
		this.members = new LinkedHashSet<>(request.members());
		this.distributionEmail = request.distributionEmail();
	}

	public void update(TeamRequest request) {
		this.name = request.name();
		this.slackId = request.slackId();
		this.members.clear();
		this.members.addAll(request.members());
		this.distributionEmail = request.distributionEmail();
	}

	public UUID getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getSlackId() {
		return slackId;
	}

	public Set<String> getMembers() {
		return members;
	}

	public String getDistributionEmail() {
		return distributionEmail;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

}
