package com.helpdeskai.ticket.repository;

import com.helpdeskai.ticket.entity.Ticket;
import com.helpdeskai.ticket.entity.TicketCategory;
import com.helpdeskai.ticket.entity.TicketPriority;
import com.helpdeskai.ticket.entity.TicketStatus;
import org.springframework.data.jpa.domain.Specification;

/** Composable JPA Specifications for filtering {@link Ticket} queries cleanly. */
public final class TicketSpecifications {

	private TicketSpecifications() {
	}

	public static Specification<Ticket> buildFilter(
			TicketStatus status,
			TicketPriority priority,
			TicketCategory category
	) {
		Specification<Ticket> spec = Specification.unrestricted();
		if (status != null) {
			spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
		}
		if (priority != null) {
			spec = spec.and((root, query, cb) -> cb.equal(root.get("priority"), priority));
		}
		if (category != null) {
			spec = spec.and((root, query, cb) -> cb.equal(root.get("category"), category));
		}
		return spec;
	}
}
