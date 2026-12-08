package com.softwarefactory.registry;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Renders every API error as RFC 9457 Problem Details; the base class covers 400s from bad input. */
@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	// shortcut: any integrity violation is reported as a uniqueness conflict, which is the only constraint a valid request can break today; inspect the constraint name if NOT NULL/FK violations become reachable.
	@ExceptionHandler(DataIntegrityViolationException.class)
	ProblemDetail conflict() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "A project with this name or githubRepo already exists");
	}

}
