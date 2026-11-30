package com.example.helpdesk.service

import com.example.helpdesk.domain.Ticket
import com.example.helpdesk.dto.ReportSummary
import com.example.helpdesk.repository.TicketRepository
import org.springframework.stereotype.Service
import java.time.Duration
import java.time.ZonedDateTime

@Service
class ReportService(
    private val ticketRepository: TicketRepository
) {
    fun getSummary(from: ZonedDateTime, to: ZonedDateTime, now: ZonedDateTime): ReportSummary {
        // Одна выборка
        val tickets = ticketRepository.findByCreatedAtGreaterThanEqualAndCreatedAtLessThan(from, to)

        val totalCreated = tickets.size.toLong()

        // Приведение к Long
        val byStatus = tickets.groupingBy { it.status }.eachCount().mapValues { it.value.toLong() }
        val byPriority = tickets.groupingBy { it.priority }.eachCount().mapValues { it.value.toLong() }

        // Просрочка
        val overdueCount = tickets.count {
            (it.status == Ticket.Status.NEW || it.status == Ticket.Status.IN_PROGRESS) &&
                    it.deadline != null && it.deadline.isBefore(now)
        }.toLong()

        // Только RESOLVED
        val resolvedTickets = tickets.filter { it.status == Ticket.Status.RESOLVED && it.closedAt != null }

        // Может быть null
        val averageResolutionTime = if (resolvedTickets.isEmpty()) {
            null
        } else {
            val totalMinutes = resolvedTickets.sumOf {
                Duration.between(it.createdAt, it.closedAt).toMinutes()
            }
            totalMinutes.toDouble() / resolvedTickets.size
        }

        return ReportSummary(
            totalCreated = totalCreated,
            byStatus = byStatus,
            byPriority = byPriority,
            overdueCount = overdueCount,
            averageResolutionTimeMinutes = averageResolutionTime
        )
    }
}