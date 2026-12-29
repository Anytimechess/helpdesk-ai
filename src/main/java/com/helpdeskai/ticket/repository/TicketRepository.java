package com.helpdeskai.ticket.repository;

import com.helpdeskai.ticket.entity.Ticket;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/** Persistence access for {@link Ticket} entities. */
public interface TicketRepository extends JpaRepository<Ticket, Long>, JpaSpecificationExecutor<Ticket> {

	/** Fetches ticket creators and assignees in the same query to avoid N+1 selects. */
	@Override
	@EntityGraph(attributePaths = {"createdBy", "assignedTo"})
	Page<Ticket> findAll(Specification<Ticket> spec, Pageable pageable);

	/** Fetches a single ticket with its creator and assignee in one query. */
	@EntityGraph(attributePaths = {"createdBy", "assignedTo"})
	Optional<Ticket> findWithUsersById(Long id);
}
