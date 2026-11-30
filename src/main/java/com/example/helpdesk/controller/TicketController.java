package com.example.helpdesk.controller;

import com.example.helpdesk.domain.StatusHistory;
import com.example.helpdesk.domain.Ticket;
import com.example.helpdesk.dto.ChangeStatusRequest;
import com.example.helpdesk.dto.CreateTicketRequest;
import com.example.helpdesk.dto.UpdateTicketRequest;
import com.example.helpdesk.service.TicketService;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping
    public ResponseEntity<Ticket> createTicket(@Valid @RequestBody CreateTicketRequest request) {
        Ticket ticket = ticketService.createTicket(
                request.getTitle(),
                request.getDescription(),
                request.getCategoryId(),
                request.getPriority(),
                request.getDeadline()
        );
        return new ResponseEntity<>(ticket, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Ticket> getTicket(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.getTicketById(id));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Ticket> changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeStatusRequest request) {
        return ResponseEntity.ok(ticketService.changeStatus(id, request.getNewStatus()));
    }

    @GetMapping("/{id}/history")
    public ResponseEntity<List<StatusHistory>> getHistory(@PathVariable Long id) {
        return ResponseEntity.ok(ticketService.getTicketHistory(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Ticket> updateTicket(@PathVariable Long id, @RequestBody UpdateTicketRequest request) {
        Ticket ticket = ticketService.updateTicket(
                id,
                request.getDescription(),
                request.getPriority(),
                request.getDeadline()
        );
        return ResponseEntity.ok(ticket);
    }

    @GetMapping
    public ResponseEntity<Page<Ticket>> getTickets(
            @RequestParam(required = false) Ticket.Status status,
            @RequestParam(required = false) Ticket.Priority priority,
            @RequestParam(required = false) Long categoryId,
            @ParameterObject Pageable pageable) {

        return ResponseEntity.ok(ticketService.getTickets(status, priority, categoryId, pageable));
    }
}