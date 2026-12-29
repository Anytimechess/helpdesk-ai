package com.helpdeskai.ticket.dto.response;

import com.helpdeskai.ticket.dto.response.TicketResponse.UserSummary;
import com.helpdeskai.ticket.entity.Ticket;
import com.helpdeskai.ticket.entity.TicketCategory;
import com.helpdeskai.ticket.entity.TicketComment;
import com.helpdeskai.ticket.entity.TicketPriority;
import com.helpdeskai.ticket.entity.TicketStatus;
import java.time.Instant;
import java.util.List;

/** Detailed ticket representation including its chronological comments. */
public record TicketDetailResponse(
		Long id,
		String title,
		String description,
		TicketStatus status,
		TicketPriority priority,
		TicketCategory category,
		UserSummary createdBy,
		UserSummary assignedTo,
		Instant createdAt,
		Instant updatedAt,
		List<CommentResponse> comments
) {

	public static TicketDetailResponse from(Ticket ticket, List<TicketComment> comments) {
		return new TicketDetailResponse(
				ticket.getId(),
				ticket.getTitle(),
				ticket.getDescription(),
				ticket.getStatus(),
				ticket.getPriority(),
				ticket.getCategory(),
				UserSummary.from(ticket.getCreatedBy()),
				UserSummary.from(ticket.getAssignedTo()),
				ticket.getCreatedAt(),
				ticket.getUpdatedAt(),
				comments.stream().map(CommentResponse::from).toList()
		);
	}
}
