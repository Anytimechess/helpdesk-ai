package com.helpdeskai.ticket.dto.response;

import com.helpdeskai.auth.entity.User;
import com.helpdeskai.ticket.entity.Ticket;
import com.helpdeskai.ticket.entity.TicketCategory;
import com.helpdeskai.ticket.entity.TicketPriority;
import com.helpdeskai.ticket.entity.TicketStatus;
import java.time.Instant;

/** Public API representation of a {@link Ticket}. Never exposes JPA entity internals. */
public record TicketResponse(
		Long id,
		String title,
		String description,
		TicketStatus status,
		TicketPriority priority,
		TicketCategory category,
		UserSummary createdBy,
		UserSummary assignedTo,
		Instant createdAt,
		Instant updatedAt
) {

	public record UserSummary(Long id, String fullName, String email) {
		public static UserSummary from(User user) {
			if (user == null) {
				return null;
			}
			return new UserSummary(user.getId(), user.getFullName(), user.getEmail());
		}
	}

	public static TicketResponse from(Ticket ticket) {
		return new TicketResponse(
				ticket.getId(),
				ticket.getTitle(),
				ticket.getDescription(),
				ticket.getStatus(),
				ticket.getPriority(),
				ticket.getCategory(),
				UserSummary.from(ticket.getCreatedBy()),
				UserSummary.from(ticket.getAssignedTo()),
				ticket.getCreatedAt(),
				ticket.getUpdatedAt()
		);
	}
}
