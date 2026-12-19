package com.health.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.health.services.RateLimiter;

/**
 * Turns exceptions that escape a controller into a proper status code with a short
 * message, instead of a generic 500 (or, before /error was permitted, a 401 that
 * logged the user out).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<String> badRequest(IllegalArgumentException e) {
		return ResponseEntity.badRequest().body(e.getMessage());
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<String> unreadable(HttpMessageNotReadableException e) {
		return ResponseEntity.badRequest().body("Malformed request body");
	}

	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<String> badCredentials(BadCredentialsException e) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
	}

	@ExceptionHandler(RateLimiter.TooManyRequestsException.class)
	public ResponseEntity<String> tooManyRequests(RateLimiter.TooManyRequestsException e) {
		return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
				.header("Retry-After", String.valueOf(e.getRetryAfterSeconds()))
				.body(e.getMessage());
	}

	@ExceptionHandler(SecurityException.class)
	public ResponseEntity<String> forbidden(SecurityException e) {
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(e.getMessage());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<String> unexpected(Exception e) {
		log.error("Unhandled exception", e);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Something went wrong. Please try again.");
	}
}
