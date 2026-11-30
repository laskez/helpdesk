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

    // Реальный Postgres в Docker
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");

    // Подмена конфига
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
}