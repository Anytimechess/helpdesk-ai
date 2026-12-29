package com.helpdeskai.ticket.entity;

import com.helpdeskai.auth.entity.User;
import com.helpdeskai.common.exception.ConflictException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** JPA entity mapped to the {@code tickets} table. */
@Entity
@Table(name = "tickets")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ticket {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 200)
	private String title;

	@Column(nullable = false, columnDefinition = "text")
	private String description;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private TicketStatus status;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private TicketPriority priority;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private TicketCategory category;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "created_by", nullable = false)
	private User createdBy;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "assigned_to")
	private User assignedTo;

	@Version
	@Column(nullable = false)
	private Long version;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	public static Ticket create(
			String title,
			String description,
			TicketPriority priority,
			TicketCategory category,
			User createdBy
	) {
		Ticket ticket = new Ticket();
		ticket.title = title;
		ticket.description = description;
		ticket.status = TicketStatus.OPEN;
		ticket.priority = priority != null ? priority : TicketPriority.MEDIUM;
		ticket.category = category != null ? category : TicketCategory.GENERAL;
		ticket.createdBy = createdBy;
		return ticket;
	}

	public void changeStatus(TicketStatus nextStatus) {
		if (!status.canTransitionTo(nextStatus)) {
			throw new ConflictException(
					"Cannot transition ticket status from " + status + " to " + nextStatus);
		}
		this.status = nextStatus;
	}

	public void ensureAcceptsComments() {
		if (this.status == TicketStatus.CLOSED) {
			throw new ConflictException("Cannot add comments to a CLOSED ticket");
		}
	}

	@PrePersist
	void onCreate() {
		Instant now = Instant.now();
		if (createdAt == null) {
			createdAt = now;
		}
		updatedAt = now;
		if (status == null) {
			status = TicketStatus.OPEN;
		}
		if (priority == null) {
			priority = TicketPriority.MEDIUM;
		}
		if (category == null) {
			category = TicketCategory.GENERAL;
		}
	}

	@PreUpdate
	void onUpdate() {
		updatedAt = Instant.now();
	}
}
