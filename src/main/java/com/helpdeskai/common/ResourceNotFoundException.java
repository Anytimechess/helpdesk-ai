package com.helpdeskai.common;

/** Thrown when a requested entity (e.g., Ticket or User) cannot be found. */
public class ResourceNotFoundException extends RuntimeException {

	public ResourceNotFoundException(String message) {
		super(message);
	}
}
