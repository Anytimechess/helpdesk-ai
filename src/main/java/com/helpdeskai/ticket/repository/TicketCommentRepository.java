package com.helpdeskai.ticket.repository;

import com.helpdeskai.ticket.entity.TicketComment;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/** Persistence access for {@link TicketComment} entities. */
public interface TicketCommentRepository extends JpaRepository<TicketComment, Long> {

	/** Loads comments chronologically with their authors in a single JOIN query. */
	@EntityGraph(attributePaths = {"author"})
	List<TicketComment> findByTicketIdOrderByCreatedAtAsc(Long ticketId);
}
