package com.helpdeskai.ticket.controller;

import com.helpdeskai.common.dto.PageResponse;
import com.helpdeskai.ticket.dto.request.AddCommentRequest;
import com.helpdeskai.ticket.dto.request.CreateTicketRequest;
import com.helpdeskai.ticket.dto.request.UpdateTicketStatusRequest;
import com.helpdeskai.ticket.dto.response.CommentResponse;
import com.helpdeskai.ticket.dto.response.TicketDetailResponse;
import com.helpdeskai.ticket.dto.response.TicketResponse;
import com.helpdeskai.ticket.entity.TicketCategory;
import com.helpdeskai.ticket.entity.TicketPriority;
import com.helpdeskai.ticket.entity.TicketStatus;
import com.helpdeskai.ticket.service.TicketService;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** REST controller exposing ticket lifecycle and comment endpoints. */
@RestController
@RequestMapping("/api/tickets")
public class TicketController {

	private final TicketService ticketService;

	public TicketController(TicketService ticketService) {
		this.ticketService = ticketService;
	}

	@PostMapping
	public ResponseEntity<TicketResponse> createTicket(@Valid @RequestBody CreateTicketRequest request) {
		TicketResponse created = ticketService.createTicket(request);
		return ResponseEntity.created(URI.create("/api/tickets/" + created.id())).body(created);
	}

	@GetMapping
	public ResponseEntity<PageResponse<TicketResponse>> listTickets(
			@RequestParam(required = false) TicketStatus status,
			@RequestParam(required = false) TicketPriority priority,
			@RequestParam(required = false) TicketCategory category,
			@PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable
	) {
		return ResponseEntity.ok(ticketService.listTickets(status, priority, category, pageable));
	}

	@GetMapping("/{id}")
	public ResponseEntity<TicketDetailResponse> getTicket(@PathVariable Long id) {
		return ResponseEntity.ok(ticketService.getTicketDetails(id));
	}

	@PostMapping("/{id}/comments")
	public ResponseEntity<CommentResponse> addComment(
			@PathVariable Long id,
			@Valid @RequestBody AddCommentRequest request
	) {
		CommentResponse created = ticketService.addComment(id, request);
		URI location = URI.create("/api/tickets/" + id + "/comments/" + created.id());
		return ResponseEntity.created(location).body(created);
	}

	@PatchMapping("/{id}/status")
	public ResponseEntity<TicketResponse> updateStatus(
			@PathVariable Long id,
			@Valid @RequestBody UpdateTicketStatusRequest request
	) {
		return ResponseEntity.ok(ticketService.updateStatus(id, request));
	}
}
