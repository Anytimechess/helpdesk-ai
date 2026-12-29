package com.helpdeskai.ticket.dto.request;

import com.helpdeskai.ticket.entity.TicketCategory;
import com.helpdeskai.ticket.entity.TicketPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new support ticket.
 * {@code createdById} is temporary for Feature 1 and will be removed once JWT auth arrives in Feature 2.
 */
public record CreateTicketRequest(
		@NotBlank(message = "Title is required")
		@Size(max = 200, message = "Title must be at most 200 characters")
		String title,

		@NotBlank(message = "Description is required")
		@Size(max = 5000, message = "Description must be at most 5000 characters")
		String description,

		TicketPriority priority,

		TicketCategory category,

		Long createdById
) {
}
