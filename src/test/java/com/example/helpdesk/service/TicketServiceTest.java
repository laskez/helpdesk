package com.example.helpdesk.service;

import com.example.helpdesk.domain.Ticket;
import com.example.helpdesk.exception.InvalidStatusTransitionException;
import com.example.helpdesk.repository.CategoryRepository;
import com.example.helpdesk.repository.StatusHistoryRepository;
import com.example.helpdesk.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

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

    @InjectMocks
    private TicketService ticketService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void changeStatus_NewToInProgress_Success() {
        // Дано: заявка в статусе NEW
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setStatus(Ticket.Status.NEW);

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
        when(ticketRepository.save(any(Ticket.class))).thenReturn(ticket);

        // Когда: переводим в IN_PROGRESS
        Ticket result = ticketService.changeStatus(1L, Ticket.Status.IN_PROGRESS);

        // Тогда: статус изменился, история сохранена
        assertEquals(Ticket.Status.IN_PROGRESS, result.getStatus());
        verify(historyRepository, times(1)).save(any());
    }

    @Test
    void changeStatus_ResolvedToInProgress_ThrowsException() {
        // Дано: заявка уже закрыта (RESOLVED)
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setStatus(Ticket.Status.RESOLVED);

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        // Когда/Тогда: пытаемся перевести в IN_PROGRESS, ждем ошибку 409
        assertThrows(InvalidStatusTransitionException.class, () -> {
            ticketService.changeStatus(1L, Ticket.Status.IN_PROGRESS);
        });

        // Проверяем, что в базу ничего не сохранилось
        verify(ticketRepository, never()).save(any(Ticket.class));
    }

    @Test
    void changeStatus_NewToResolved_ThrowsException() {
        // Дано: заявка в статусе NEW
        Ticket ticket = new Ticket();
        ticket.setId(1L);
        ticket.setStatus(Ticket.Status.NEW);

        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));

        // Когда/Тогда: пытаемся перепрыгнуть в RESOLVED (запрещено)
        assertThrows(InvalidStatusTransitionException.class, () -> {
            ticketService.changeStatus(1L, Ticket.Status.RESOLVED);
        });
    }
}