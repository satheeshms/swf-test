package com.softwarefactory.registry.project.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Client-writable fields only, so a client-supplied id, createdAt or updatedAt is dropped on read. */
public record ProjectRequest(
		@NotBlank @Size(max = 100) String name,
		@NotBlank @Pattern(regexp = "[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+", message = "must be in owner/repo format") String githubRepo,
		@NotBlank @Email String ownerEmail,
		@NotBlank @Pattern(regexp = "https://linear\\.app/.+", message = "must be an https://linear.app/ URL") String linearProjectUrl,
		@NotBlank @Size(max = 100) String teamName,
		/** Required on create; ignored on update, so the creator never changes. */
		@NotBlank(groups = OnCreate.class) @Email String createdBy,
		/** Required on update; ignored on create. */
		@NotBlank(groups = OnUpdate.class) @Email String updatedBy) {
}
