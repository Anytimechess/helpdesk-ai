package com.helpdeskai.ticket;

import com.helpdeskai.auth.User;
import com.helpdeskai.auth.UserRepository;
import com.helpdeskai.common.PageResponse;
import com.helpdeskai.common.ResourceNotFoundException;
import java.util.List;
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
	private final TicketCommentRepository ticketCommentRepository;
	private final UserRepository userRepository;

	public TicketService(
			TicketRepository ticketRepository,
			TicketCommentRepository ticketCommentRepository,
			UserRepository userRepository
	) {
		this.ticketRepository = ticketRepository;
		this.ticketCommentRepository = ticketCommentRepository;
		this.userRepository = userRepository;
	}

	@Transactional
	public TicketResponse createTicket(CreateTicketRequest request) {
		long userId = request.createdById() != null ? request.createdById() : DEFAULT_DEV_USER_ID;
		User creator = findUser(userId);

		Ticket ticket = Ticket.create(
				request.title().trim(),
				request.description().trim(),
				request.priority(),
				request.category(),
				creator
		);
		Ticket saved = ticketRepository.save(ticket);
		return TicketResponse.from(saved);
	}

	@Transactional(readOnly = true)
	public PageResponse<TicketResponse> listTickets(
			TicketStatus status,
			TicketPriority priority,
			TicketCategory category,
			Pageable pageable
	) {
		Pageable boundedPageable = clampPageSize(pageable);
		Specification<Ticket> spec = TicketSpecifications.buildFilter(status, priority, category);
		Page<TicketResponse> page = ticketRepository.findAll(spec, boundedPageable)
				.map(TicketResponse::from);
		return PageResponse.from(page);
	}

	@Transactional(readOnly = true)
	public TicketDetailResponse getTicketDetails(Long ticketId) {
		Ticket ticket = findTicketWithUsers(ticketId);
		List<TicketComment> comments = ticketCommentRepository.findByTicketIdOrderByCreatedAtAsc(ticketId);
		return TicketDetailResponse.from(ticket, comments);
	}

	@Transactional
	public CommentResponse addComment(Long ticketId, AddCommentRequest request) {
		Ticket ticket = ticketRepository.findById(ticketId)
				.orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));
		ticket.ensureAcceptsComments();

		long authorId = request.authorId() != null ? request.authorId() : DEFAULT_DEV_USER_ID;
		User author = findUser(authorId);

		TicketComment comment = TicketComment.create(
				ticket,
				author,
				request.body().trim(),
				Boolean.TRUE.equals(request.isInternal())
		);
		TicketComment saved = ticketCommentRepository.save(comment);
		return CommentResponse.from(saved);
	}

	@Transactional
	public TicketResponse updateStatus(Long ticketId, UpdateTicketStatusRequest request) {
		Ticket ticket = findTicketWithUsers(ticketId);
		ticket.changeStatus(request.status());
		Ticket saved = ticketRepository.saveAndFlush(ticket);
		return TicketResponse.from(saved);
	}

	private Ticket findTicketWithUsers(Long ticketId) {
		return ticketRepository.findWithUsersById(ticketId)
				.orElseThrow(() -> new ResourceNotFoundException("Ticket not found with id: " + ticketId));
	}

	private User findUser(Long userId) {
		return userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
	}

	private Pageable clampPageSize(Pageable pageable) {
		int safeSize = Math.min(Math.max(pageable.getPageSize(), 1), MAX_PAGE_SIZE);
		return PageRequest.of(pageable.getPageNumber(), safeSize, pageable.getSort());
	}
}
