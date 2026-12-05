package com.example.helpdesk.service;

import com.example.helpdesk.domain.Category;
import com.example.helpdesk.domain.Ticket;
import com.example.helpdesk.exception.InvalidStatusTransitionException;
import com.example.helpdesk.exception.ResourceNotFoundException;
import com.example.helpdesk.repository.CategoryRepository;
import com.example.helpdesk.repository.StatusHistoryRepository;
import com.example.helpdesk.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;
    @Mock
    private CategoryRepository categoryRepository;
    @Mock
    private StatusHistoryRepository historyRepository;
    @Mock
    private Clock clock;

    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(clock.instant()).thenReturn(Instant.parse("2026-01-01T12:00:00Z"));
        when(clock.getZone()).thenReturn(ZoneOffset.UTC);
        ticketService = new TicketService(ticketRepository, categoryRepository, historyRepository, clock);
    }

    @Test
    void changeStatus_NewToInProgress_Success() {
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setStatus(Ticket.Status.NEW);

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(ticketRepository.save(any(Ticket.class))).thenReturn(ticket);

        Ticket result = ticketService.changeStatus(1L, Ticket.Status.IN_PROGRESS);

        assertEquals(Ticket.Status.IN_PROGRESS, result.getStatus());
        verify(historyRepository, times(1)).save(any());
    }

    @Test
    void changeStatus_ResolvedToInProgress_ThrowsException() {
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setStatus(Ticket.Status.RESOLVED);

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        assertThrows(InvalidStatusTransitionException.class, () -> {
            ticketService.changeStatus(1L, Ticket.Status.IN_PROGRESS);
        });

        verify(ticketRepository, never()).save(any(Ticket.class));
    }

    @Test
    void changeStatus_NewToResolved_ThrowsException() {
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setStatus(Ticket.Status.NEW);

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        assertThrows(InvalidStatusTransitionException.class, () -> {
            ticketService.changeStatus(1L, Ticket.Status.RESOLVED);
        });
    }

    @Test
    void updateTicket_WhenResolved_ThrowsException() {
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setStatus(Ticket.Status.RESOLVED);
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        assertThrows(InvalidStatusTransitionException.class, () -> {
            ticketService.updateTicket(1L, "Новое описание", Ticket.Priority.HIGH, null);
        });
    }

    @Test
    void createTicket_WhenCategoryNotFound_ThrowsException() {
        when(categoryRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            ticketService.createTicket("Тест", "Описание", 999L, Ticket.Priority.HIGH, null);
        });
    }

    @Test
    void getTicketById_WhenNotFound_ThrowsException() {
        when(ticketRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            ticketService.getTicketById(999L);
        });
    }

    @Test
    void createTicket_WithValidData_Success() {
        Category category = new Category("IT");
        category.setId(1L);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> {
            Ticket t = invocation.getArgument(0);
            t.setId(1L);
            return t;
        });

        Ticket result = ticketService.createTicket(
                "Тестовая заявка",
                "Описание",
                1L,
                Ticket.Priority.HIGH,
                null
        );

        assertNotNull(result.getId());
        assertEquals("Тестовая заявка", result.getTitle());
        assertEquals(Ticket.Status.NEW, result.getStatus());
        assertEquals(Ticket.Priority.HIGH, result.getPriority());
        verify(ticketRepository, times(1)).save(any(Ticket.class));
    }
}