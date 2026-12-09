package com.softwarefactory.registry.team.model;

import java.util.List;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Client-writable fields only, so a client-supplied id, createdAt or updatedAt is dropped on read. */
public record TeamRequest(
		@NotBlank @Size(max = 100) String name,
		@NotBlank @Size(max = 50) String slackId,
		/** Member email addresses; may be empty. */
		@NotNull List<@NotBlank @Email String> members,
		@NotBlank @Email String distributionEmail) {
}
