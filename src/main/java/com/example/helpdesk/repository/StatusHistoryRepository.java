package com.example.helpdesk.repository;

import com.example.helpdesk.domain.StatusHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StatusHistoryRepository extends JpaRepository<StatusHistory, Long> {
    // Сортировка по времени
    List<StatusHistory> findByTicketIdOrderByChangedAtAsc(Long ticketId);
}