package com.example.helpdesk.service;

import com.example.helpdesk.domain.Category;
import com.example.helpdesk.domain.StatusHistory;
import com.example.helpdesk.domain.Ticket;
import com.example.helpdesk.exception.InvalidStatusTransitionException;
import com.example.helpdesk.exception.ResourceNotFoundException;
import com.example.helpdesk.repository.CategoryRepository;
import com.example.helpdesk.repository.StatusHistoryRepository;
import com.example.helpdesk.repository.TicketRepository;
import com.example.helpdesk.repository.TicketSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.ZonedDateTime;
import java.util.List;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final CategoryRepository categoryRepository;
    private final StatusHistoryRepository historyRepository;
    private final Clock clock;

    public TicketService(TicketRepository ticketRepository,
                         CategoryRepository categoryRepository,
                         StatusHistoryRepository historyRepository,
                         Clock clock) {
        this.ticketRepository = ticketRepository;
        this.categoryRepository = categoryRepository;
        this.historyRepository = historyRepository;
        this.clock = clock;
    }

    @Transactional
    public Ticket createTicket(String title, String description, Long categoryId, Ticket.Priority priority, ZonedDateTime deadline) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Категория не найдена"));

        Ticket ticket = new Ticket();
        ticket.setTitle(title);
        ticket.setDescription(description);
        ticket.setCategory(category);
        ticket.setPriority(priority);
        ticket.setStatus(Ticket.Status.NEW);
        ticket.setCreatedAt(ZonedDateTime.now(clock));
        ticket.setDeadline(deadline);

        return ticketRepository.save(ticket);
    }

    @Transactional(readOnly = true)
    public Ticket getTicketById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Заявка с ID " + id + " не найдена"));
    }

    @Transactional
    public Ticket changeStatus(Long ticketId, Ticket.Status newStatus) {
        Ticket ticket = getTicketById(ticketId);
        Ticket.Status oldStatus = ticket.getStatus();

        if (oldStatus == Ticket.Status.RESOLVED || oldStatus == Ticket.Status.CANCELLED) {
            throw new InvalidStatusTransitionException("Нельзя изменить статус закрытой или отменённой заявки");
        }

        if (oldStatus == Ticket.Status.NEW) {
            if (newStatus != Ticket.Status.IN_PROGRESS && newStatus != Ticket.Status.CANCELLED) {
                throw new InvalidStatusTransitionException("Из NEW можно перейти только в IN_PROGRESS или CANCELLED");
            }
        } else if (oldStatus == Ticket.Status.IN_PROGRESS) {
            if (newStatus != Ticket.Status.RESOLVED && newStatus != Ticket.Status.CANCELLED) {
                throw new InvalidStatusTransitionException("Из IN_PROGRESS можно перейти только в RESOLVED или CANCELLED");
            }
        }

        ticket.setStatus(newStatus);
        if (newStatus == Ticket.Status.RESOLVED || newStatus == Ticket.Status.CANCELLED) {
            ticket.setClosedAt(ZonedDateTime.now(clock));
        }

        // История в одной транзакции
        StatusHistory history = new StatusHistory(ticket, oldStatus, newStatus, ZonedDateTime.now(clock));
        historyRepository.save(history);

        return ticketRepository.save(ticket);
    }

    @Transactional(readOnly = true)
    public List<StatusHistory> getTicketHistory(Long ticketId) {
        getTicketById(ticketId);
        return historyRepository.findByTicketIdOrderByChangedAtAsc(ticketId);
    }

    @Transactional
    public Ticket updateTicket(Long id, String description, Ticket.Priority priority, ZonedDateTime deadline) {
        Ticket ticket = getTicketById(id);

        if (ticket.getStatus() == Ticket.Status.RESOLVED || ticket.getStatus() == Ticket.Status.CANCELLED) {
            throw new InvalidStatusTransitionException("Нельзя редактировать закрытую или отменённую заявку");
        }

        if (description != null) ticket.setDescription(description);
        if (priority != null) ticket.setPriority(priority);
        if (deadline != null) ticket.setDeadline(deadline);

        return ticketRepository.save(ticket);
    }

    @Transactional(readOnly = true)
    public Page<Ticket> getTickets(
            Ticket.Status status, Ticket.Priority priority, Long categoryId,
            Pageable pageable) {

        Specification<Ticket> spec = Specification.where(
                        TicketSpecifications.hasStatus(status))
                .and(TicketSpecifications.hasPriority(priority))
                .and(TicketSpecifications.hasCategoryId(categoryId));

        return ticketRepository.findAll(spec, pageable);
    }
}