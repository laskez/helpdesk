package com.example.helpdesk.service;

import com.example.helpdesk.domain.Ticket;
import com.example.helpdesk.exception.InvalidStatusTransitionException;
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
    private Clock clock; // Мок времени

    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // Фиксируем время для тестов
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
}