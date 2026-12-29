package com.helpdeskai.ticket.service;

import com.helpdeskai.auth.entity.User;
import com.helpdeskai.auth.repository.UserRepository;
import com.helpdeskai.common.dto.PageResponse;
import com.helpdeskai.common.exception.ResourceNotFoundException;
import com.helpdeskai.common.util.PaginationUtils;
import com.helpdeskai.ticket.dto.request.AddCommentRequest;
import com.helpdeskai.ticket.dto.request.CreateTicketRequest;
import com.helpdeskai.ticket.dto.request.UpdateTicketStatusRequest;
import com.helpdeskai.ticket.dto.response.CommentResponse;
import com.helpdeskai.ticket.dto.response.TicketDetailResponse;
import com.helpdeskai.ticket.dto.response.TicketResponse;
import com.helpdeskai.ticket.entity.Ticket;
import com.helpdeskai.ticket.entity.TicketCategory;
import com.helpdeskai.ticket.entity.TicketComment;
import com.helpdeskai.ticket.entity.TicketPriority;
import com.helpdeskai.ticket.entity.TicketStatus;
import com.helpdeskai.ticket.repository.TicketCommentRepository;
import com.helpdeskai.ticket.repository.TicketRepository;
import com.helpdeskai.ticket.repository.TicketSpecifications;
import java.util.List;
import org.springframework.data.domain.Page;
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
		Pageable boundedPageable = PaginationUtils.clampPageSize(pageable, MAX_PAGE_SIZE);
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
}
