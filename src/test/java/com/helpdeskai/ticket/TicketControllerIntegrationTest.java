package com.helpdeskai.ticket;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.helpdeskai.TestcontainersConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class TicketControllerIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private TicketRepository ticketRepository;

	@BeforeEach
	void setUp() {
		ticketRepository.deleteAll();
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

	private void createTicket(String title, String description, String priority, String category) throws Exception {
		String body = """
				{
				  "title": "%s",
				  "description": "%s",
				  "priority": "%s",
				  "category": "%s"
				}
				""".formatted(title, description, priority, category);

		mockMvc.perform(post("/api/tickets")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated());
	}
}
