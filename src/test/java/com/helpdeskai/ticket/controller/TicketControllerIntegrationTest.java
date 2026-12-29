package com.helpdeskai.ticket.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.helpdeskai.TestcontainersConfiguration;
import com.helpdeskai.ticket.repository.TicketCommentRepository;
import com.helpdeskai.ticket.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class TicketControllerIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private TicketRepository ticketRepository;

	@Autowired
	private TicketCommentRepository ticketCommentRepository;

	@BeforeEach
	void setUp() {
		ticketCommentRepository.deleteAllInBatch();
		ticketRepository.deleteAllInBatch();
	}

	@Test
	void createTicket_validRequest_returns201AndPersistsDefaults() throws Exception {
		String body = """
				{
				  "title": "Charged twice on checkout",
				  "description": "My card was charged twice for order #4412."
				}
				""";

		mockMvc.perform(post("/api/tickets")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", containsString("/api/tickets/")))
				.andExpect(jsonPath("$.id").isNumber())
				.andExpect(jsonPath("$.title").value("Charged twice on checkout"))
				.andExpect(jsonPath("$.status").value("OPEN"))
				.andExpect(jsonPath("$.priority").value("MEDIUM"))
				.andExpect(jsonPath("$.category").value("GENERAL"))
				.andExpect(jsonPath("$.createdBy.id").value(1))
				.andExpect(jsonPath("$.createdBy.fullName").value("Demo Customer"));
	}

	@Test
	void createTicket_blankTitle_returns400WithFieldErrors() throws Exception {
		String body = """
				{
				  "title": "   ",
				  "description": "Missing title should trigger validation."
				}
				""";

		mockMvc.perform(post("/api/tickets")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400))
				.andExpect(jsonPath("$.fieldErrors.title").exists());
	}

	@Test
	void createTicket_unknownUser_returns404() throws Exception {
		String body = """
				{
				  "title": "Login issue",
				  "description": "Cannot sign in.",
				  "createdById": 9999
				}
				""";

		mockMvc.perform(post("/api/tickets")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.message").value(containsString("9999")));
	}

	@Test
	void listTickets_filtersByStatusAndPriorityAndPaginates() throws Exception {
		createTicket("High billing issue 1", "Duplicate invoice", "HIGH", "BILLING");
		createTicket("High billing issue 2", "Card declined error", "HIGH", "BILLING");
		createTicket("Low general question", "How to export CSV?", "LOW", "GENERAL");

		mockMvc.perform(get("/api/tickets")
						.param("status", "OPEN")
						.param("priority", "HIGH")
						.param("page", "0")
						.param("size", "1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.content", hasSize(1)))
				.andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.size").value(1))
				.andExpect(jsonPath("$.totalElements").value(2))
				.andExpect(jsonPath("$.totalPages").value(2))
				.andExpect(jsonPath("$.last").value(false));
	}

	@Test
	void listTickets_invalidStatusParam_returns400() throws Exception {
		mockMvc.perform(get("/api/tickets").param("status", "NOT_A_REAL_STATUS"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(400));
	}

	@Test
	void getTicketDetails_withComments_returnsOrderedComments() throws Exception {
		long ticketId = createTicket("Cannot download invoice", "PDF returns 500", "HIGH", "BILLING");

		mockMvc.perform(post("/api/tickets/" + ticketId + "/comments")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "body": "Still failing after refresh.",
								  "authorId": 1
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", containsString("/api/tickets/" + ticketId + "/comments/")))
				.andExpect(jsonPath("$.isInternal").value(false))
				.andExpect(jsonPath("$.author.id").value(1));

		mockMvc.perform(post("/api/tickets/" + ticketId + "/comments")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "body": "Internal note: reproducing on billing service.",
								  "isInternal": true,
								  "authorId": 2
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.isInternal").value(true))
				.andExpect(jsonPath("$.author.id").value(2));

		mockMvc.perform(get("/api/tickets/" + ticketId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(ticketId))
				.andExpect(jsonPath("$.comments", hasSize(2)))
				.andExpect(jsonPath("$.comments[0].body").value("Still failing after refresh."))
				.andExpect(jsonPath("$.comments[0].isInternal").value(false))
				.andExpect(jsonPath("$.comments[1].body").value("Internal note: reproducing on billing service."))
				.andExpect(jsonPath("$.comments[1].isInternal").value(true));
	}

	@Test
	void getTicketDetails_missingTicket_returns404() throws Exception {
		mockMvc.perform(get("/api/tickets/99999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void addComment_blankBody_returns400() throws Exception {
		long ticketId = createTicket("Need help", "Cannot upload avatar", "LOW", "ACCOUNT");

		mockMvc.perform(post("/api/tickets/" + ticketId + "/comments")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "body": "   "
								}
								"""))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fieldErrors.body").exists());
	}

	@Test
	void updateStatus_enforcesValidTransitionsAndTerminalClosed() throws Exception {
		long ticketId = createTicket("Checkout bug", "Button unresponsive", "URGENT", "BUG");

		// OPEN -> IN_PROGRESS -> RESOLVED -> IN_PROGRESS (reopen) -> CLOSED
		patchStatus(ticketId, "IN_PROGRESS").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("IN_PROGRESS"));
		patchStatus(ticketId, "RESOLVED").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("RESOLVED"));
		patchStatus(ticketId, "IN_PROGRESS").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("IN_PROGRESS"));
		patchStatus(ticketId, "CLOSED").andExpect(status().isOk()).andExpect(jsonPath("$.status").value("CLOSED"));

		// CLOSED is strictly terminal: reopening or commenting returns 409 Conflict
		patchStatus(ticketId, "OPEN")
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409));

		mockMvc.perform(post("/api/tickets/" + ticketId + "/comments")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "body": "Can I reopen this?"
								}
								"""))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.status").value(409));
	}

	private ResultActions patchStatus(long ticketId, String newStatus) throws Exception {
		return mockMvc.perform(patch("/api/tickets/" + ticketId + "/status")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{
						  "status": "%s"
						}
						""".formatted(newStatus)));
	}

	private long createTicket(String title, String description, String priority, String category) throws Exception {
		String body = """
				{
				  "title": "%s",
				  "description": "%s",
				  "priority": "%s",
				  "category": "%s"
				}
				""".formatted(title, description, priority, category);

		MvcResult result = mockMvc.perform(post("/api/tickets")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated())
				.andReturn();

		String location = result.getResponse().getHeader("Location");
		return Long.parseLong(location.substring(location.lastIndexOf('/') + 1));
	}
}
