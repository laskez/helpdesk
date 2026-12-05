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

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Testcontainers
class E2ETest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("testdb").withUsername("test").withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Autowired
    private RestTestClient restClient;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private TicketRepository ticketRepository;

    private Category testCategory;

    @BeforeEach
    void setUp() {
        ticketRepository.deleteAll();
        categoryRepository.deleteAll();
        testCategory = categoryRepository.save(new Category("IT"));
    }

    @Test
    void fullLifecycle_FromCreationToResolution() {
        var created = restClient.post().uri("/api/tickets").body(Map.of(
                        "title", "E2E тест", "categoryId", testCategory.getId(), "priority", "HIGH",
                        "deadline", ZonedDateTime.now().plusDays(1).toString()))
                .exchange().expectStatus().isCreated().expectBody(Ticket.class).returnResult().getResponseBody();

        Long id = created.getId();

        restClient.patch().uri("/api/tickets/" + id + "/status").body(Map.of("newStatus", "IN_PROGRESS"))
                .exchange().expectStatus().isOk();

        restClient.patch().uri("/api/tickets/" + id + "/status").body(Map.of("newStatus", "RESOLVED"))
                .exchange().expectStatus().isOk();

        restClient.get().uri("/api/tickets/" + id + "/history")
                .exchange().expectStatus().isOk()
                .expectBody().jsonPath("$.length()").isEqualTo(2);
    }

    @Test
    void forbiddenOperation_DoesNotChangeData() {
        var created = restClient.post().uri("/api/tickets").body(Map.of(
                        "title", "Запрещенная операция", "categoryId", testCategory.getId(), "priority", "LOW",
                        "deadline", ZonedDateTime.now().plusDays(1).toString()))
                .exchange().expectStatus().isCreated().expectBody(Ticket.class).returnResult().getResponseBody();

        Long id = created.getId();

        restClient.patch().uri("/api/tickets/" + id + "/status").body(Map.of("newStatus", "RESOLVED"))
                .exchange().expectStatus().isEqualTo(409);

        restClient.get().uri("/api/tickets/" + id)
                .exchange().expectStatus().isOk().expectBody().jsonPath("$.status").isEqualTo("NEW");
    }
}