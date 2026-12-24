package com.helpdeskai.ticket;

import com.helpdeskai.ticket.TicketResponse.UserSummary;
import java.time.Instant;

/** Public API representation of a {@link TicketComment}. */
public record CommentResponse(
		Long id,
		Long ticketId,
		String body,
		boolean isInternal,
		UserSummary author,
		Instant createdAt
) {

	public static CommentResponse from(TicketComment comment) {
		return new CommentResponse(
				comment.getId(),
				comment.getTicket().getId(),
				comment.getBody(),
				comment.isInternal(),
				UserSummary.from(comment.getAuthor()),
				comment.getCreatedAt()
		);
	}
}
