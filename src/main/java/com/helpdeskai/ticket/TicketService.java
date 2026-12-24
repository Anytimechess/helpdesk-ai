package com.helpdeskai.ticket;

import com.helpdeskai.auth.User;
import com.helpdeskai.auth.UserRepository;
import com.helpdeskai.common.PageResponse;
import com.helpdeskai.common.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Business logic and transaction boundaries for ticket operations. */
@Service
public class TicketService {

	private static final long DEFAULT_DEV_USER_ID = 1L;
	private static final int MAX_PAGE_SIZE = 50;

	private final TicketRepository ticketRepository;
	private final UserRepository userRepository;

	public TicketService(TicketRepository ticketRepository, UserRepository userRepository) {
		this.ticketRepository = ticketRepository;
		this.userRepository = userRepository;
	}

	@Transactional
	public TicketResponse createTicket(CreateTicketRequest request) {
		long userId = request.createdById() != null ? request.createdById() : DEFAULT_DEV_USER_ID;
		User creator = userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

		Ticket ticket = Ticket.create(
				request.title().trim(),
				request.description().trim(),
				request.priority(),
				request.category(),
				creator);
		Ticket saved = ticketRepository.save(ticket);
		return TicketResponse.from(saved);
	}

	@Transactional(readOnly = true)
	public PageResponse<TicketResponse> listTickets(
			TicketStatus status,
			TicketPriority priority,
			TicketCategory category,
			Pageable pageable) {
		Pageable boundedPageable = clampPageSize(pageable);
		Specification<Ticket> spec = TicketSpecifications.buildFilter(status, priority, category);
		Page<TicketResponse> page = ticketRepository.findAll(spec, boundedPageable)
				.map(TicketResponse::from);
		return PageResponse.from(page);
	}

	private Pageable clampPageSize(Pageable pageable) {
		int safeSize = Math.min(Math.max(pageable.getPageSize(), 1), MAX_PAGE_SIZE);
		return PageRequest.of(pageable.getPageNumber(), safeSize, pageable.getSort());
	}
}
