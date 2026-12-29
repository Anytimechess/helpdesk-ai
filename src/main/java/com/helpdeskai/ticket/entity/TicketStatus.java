package com.helpdeskai.ticket.entity;

/** Lifecycle states for a support ticket with explicit transition rules (CLOSED is terminal). */
public enum TicketStatus {
	OPEN,
	IN_PROGRESS,
	RESOLVED,
	CLOSED;

	public boolean canTransitionTo(TicketStatus next) {
		if (next == null) {
			return false;
		}
		if (this == next) {
			return true;
		}
		return switch (this) {
			case OPEN -> next == IN_PROGRESS || next == RESOLVED || next == CLOSED;
			case IN_PROGRESS -> next == OPEN || next == RESOLVED || next == CLOSED;
			case RESOLVED -> next == IN_PROGRESS || next == CLOSED;
			case CLOSED -> false;
		};
	}
}
