package com.example.helpdesk.dto;

import com.example.helpdesk.domain.Ticket;
import lombok.Data;
import java.time.ZonedDateTime;

@Data
public class UpdateTicketRequest {
    private String description;
    private Ticket.Priority priority;
    private ZonedDateTime deadline;
}