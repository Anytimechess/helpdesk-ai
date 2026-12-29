package com.helpdeskai.common.exception;

import java.time.Instant;
import java.util.Map;

/** Standard JSON payload returned by {@link GlobalExceptionHandler} for API errors. */
public record ApiError(
		Instant timestamp,
		int status,
		String error,
		String message,
		String path,
		Map<String, String> fieldErrors
) {

	public static ApiError of(int status, String error, String message, String path) {
		return new ApiError(Instant.now(), status, error, message, path, Map.of());
	}

	public static ApiError validation(String message, String path, Map<String, String> fieldErrors) {
		return new ApiError(Instant.now(), 400, "Bad Request", message, path, fieldErrors);
	}
}
