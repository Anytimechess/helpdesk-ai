package com.helpdeskai.ticket.entity;

import com.helpdeskai.auth.entity.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** JPA entity mapped to the {@code ticket_comments} table. */
@Entity
@Table(name = "ticket_comments")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TicketComment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "ticket_id", nullable = false)
	private Ticket ticket;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "author_id", nullable = false)
	private User author;

	@Column(nullable = false, columnDefinition = "text")
	private String body;

	@Column(name = "is_internal", nullable = false)
	private boolean internal;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	public static TicketComment create(Ticket ticket, User author, String body, boolean internal) {
		TicketComment comment = new TicketComment();
		comment.ticket = ticket;
		comment.author = author;
		comment.body = body;
		comment.internal = internal;
		return comment;
	}

	@PrePersist
	void onCreate() {
		if (createdAt == null) {
			createdAt = Instant.now();
		}
	}
}
