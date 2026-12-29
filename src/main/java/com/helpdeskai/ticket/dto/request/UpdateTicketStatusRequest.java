package com.helpdeskai.ticket.dto.request;

import com.helpdeskai.ticket.entity.TicketStatus;
import jakarta.validation.constraints.NotNull;

/** Request DTO for updating a ticket's lifecycle status. */
public record UpdateTicketStatusRequest(
		@NotNull(message = "Status is required")
		TicketStatus status
) {
}
