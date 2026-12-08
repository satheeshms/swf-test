package com.softwarefactory.registry.project;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Details of the user who created a project. */
@Embeddable
public record UserDetails(@Column(name = "created_by_email_id") @NotBlank @Email String emailId) {
}
