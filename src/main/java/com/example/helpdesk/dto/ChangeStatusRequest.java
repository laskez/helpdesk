package com.example.helpdesk.dto;

import com.example.helpdesk.domain.Ticket;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChangeStatusRequest {
    @NotNull(message = "Новый статус обязателен")
    private Ticket.Status newStatus;
}