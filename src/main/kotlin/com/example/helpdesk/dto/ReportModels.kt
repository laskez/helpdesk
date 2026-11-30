package com.example.helpdesk.dto

import com.example.helpdesk.domain.Ticket

data class ReportSummary(
    val totalCreated: Long,
    val byStatus: Map<Ticket.Status, Long>,
    val byPriority: Map<Ticket.Priority, Long>,
    val overdueCount: Long,
    val averageResolutionTimeMinutes: Double?
)