package com.example.helpdesk.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.ZonedDateTime;

@Entity
@Table(name = "status_history")
@Getter
@Setter
@NoArgsConstructor
public class StatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Для аудита
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @Enumerated(EnumType.STRING)
    @Column(name = "old_status", length = 20)
    private Ticket.Status oldStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 20)
    private Ticket.Status newStatus;

    @Column(name = "changed_at", nullable = false)
    private ZonedDateTime changedAt;

    public StatusHistory(Ticket ticket, Ticket.Status oldStatus, Ticket.Status newStatus, ZonedDateTime changedAt) {
        this.ticket = ticket;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedAt = changedAt;
    }

    // Для Kotlin
    public Ticket.Status getOldStatus() { return oldStatus; }
    public Ticket.Status getNewStatus() { return newStatus; }
    public ZonedDateTime getChangedAt() { return changedAt; }
}