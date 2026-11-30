package com.example.helpdesk;

import com.example.helpdesk.domain.Category;
import com.example.helpdesk.domain.Ticket;
import com.example.helpdesk.repository.CategoryRepository;
import com.example.helpdesk.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.ZonedDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Testcontainers
class TicketIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private RestTestClient restClient;

    @Autowired
    private TicketRepository ticketRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private Category testCategory;

    @BeforeEach
    void setUp() {
        ticketRepository.deleteAll();
        categoryRepository.deleteAll();
        // Сохраняем ID
        testCategory = categoryRepository.save(new Category("IT"));
    }

    @Test
    void createTicket_ShouldReturnCreatedTicket() {
        Map<String, Object> request = Map.of(
                "title", "Интеграционный тест",
                "description", "Проверка работы с БД",
                "categoryId", testCategory.getId(),
                "priority", "HIGH",
                "deadline", ZonedDateTime.now().plusDays(1).toString()
        );

        restClient.post()
                .uri("/api/tickets")
                .body(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody(Ticket.class)
                .value(ticket -> {
                    assertNotNull(ticket.getId());
                    assertEquals("Интеграционный тест", ticket.getTitle());
                });

        assertEquals(1, ticketRepository.count());
    }

    @Test
    void getTicket_WhenNotFound_ShouldReturn404() {
        restClient.get()
                .uri("/api/tickets/999")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void changeStatus_ShouldCreateHistory() {
        var created = restClient.post().uri("/api/tickets").body(Map.of(
                        "title", "Тест смены статуса", "categoryId", testCategory.getId(),
                        "priority", "MEDIUM", "deadline", ZonedDateTime.now().plusDays(1).toString()))
                .exchange().expectStatus().isCreated().expectBody(Ticket.class).returnResult().getResponseBody();

        Long id = created.getId();

        restClient.patch().uri("/api/tickets/" + id + "/status")
                .body(Map.of("newStatus", "IN_PROGRESS"))
                .exchange().expectStatus().isOk();

        restClient.get().uri("/api/tickets/" + id + "/history")
                .exchange().expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].oldStatus").isEqualTo("NEW")
                .jsonPath("$[0].newStatus").isEqualTo("IN_PROGRESS");
    }

    @Test
    void getTickets_WithFilter_ShouldReturnFilteredList() {
        restClient.post().uri("/api/tickets").body(Map.of(
                        "title", "Заявка 1", "categoryId", testCategory.getId(), "priority", "HIGH", "deadline", ZonedDateTime.now().plusDays(1).toString()))
                .exchange().expectStatus().isCreated();

        restClient.post().uri("/api/tickets").body(Map.of(
                        "title", "Заявка 2", "categoryId", testCategory.getId(), "priority", "LOW", "deadline", ZonedDateTime.now().plusDays(1).toString()))
                .exchange().expectStatus().isCreated();

        restClient.get().uri("/api/tickets?priority=HIGH")
                .exchange().expectStatus().isOk()
                .expectBody()
                .jsonPath("$.totalElements").isEqualTo(1)
                .jsonPath("$.content[0].title").isEqualTo("Заявка 1");
    }

    @Test
    void changeStatus_WhenInvalidTransition_ShouldReturn409AndNotChangeData() {
        var created = restClient.post().uri("/api/tickets").body(Map.of(
                        "title", "Тест 409", "categoryId", testCategory.getId(), "priority", "HIGH", "deadline", ZonedDateTime.now().plusDays(1).toString()))
                .exchange().expectStatus().isCreated().expectBody(Ticket.class).returnResult().getResponseBody();

        Long id = created.getId();

        restClient.patch().uri("/api/tickets/" + id + "/status")
                .body(Map.of("newStatus", "RESOLVED"))
                .exchange().expectStatus().isEqualTo(409);

        restClient.get().uri("/api/tickets/" + id)
                .exchange().expectStatus().isOk()
                .expectBody()
                .jsonPath("$.status").isEqualTo("NEW");
    }

    @Test
    void createTicket_WithInvalidData_ShouldReturn400() {
        restClient.post().uri("/api/tickets")
                .body(Map.of("categoryId", testCategory.getId(), "priority", "LOW"))
                .exchange().expectStatus().isBadRequest();
    }
}