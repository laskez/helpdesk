package com.example.helpdesk.dto;

import com.example.helpdesk.domain.Ticket;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.ZonedDateTime;

@Data
public class CreateTicketRequest {
    @NotBlank(message = "Заголовок обязателен")
    private String title;

    private String description;

    @NotNull(message = "ID категории обязателен")
    private Long categoryId;

    @NotNull(message = "Приоритет обязателен")
    private Ticket.Priority priority;

    private ZonedDateTime deadline;
}