package com.helpdeskai.ticket.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for adding a comment to a ticket.
 * {@code authorId} is temporary for Feature 1 and will be removed once JWT auth arrives in Feature 2.
 */
public record AddCommentRequest(
		@NotBlank(message = "Comment body is required")
		@Size(max = 5000, message = "Comment body must be at most 5000 characters")
		String body,

		Boolean isInternal,

		Long authorId
) {
}
