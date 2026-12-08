package com.softwarefactory.registry.project;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Client-supplied fields of a project; id and timestamps are set by the server. */
public record ProjectRequest(
		@NotBlank @Size(max = 100) String name,
		@NotBlank @Pattern(regexp = "[A-Za-z0-9-]+/[A-Za-z0-9._-]+", message = "must be in owner/repo format") String githubRepo,
		@NotBlank @Email String ownerEmail,
		@NotBlank @Pattern(regexp = "https://linear\\.app/\\S+", message = "must be an https://linear.app/ URL") String linearProjectUrl,
		@NotBlank @Size(max = 100) String teamName) {
}
