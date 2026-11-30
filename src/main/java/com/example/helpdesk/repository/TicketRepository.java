package com.example.helpdesk.repository;

import com.example.helpdesk.domain.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.time.ZonedDateTime;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long>, JpaSpecificationExecutor<Ticket> {

    // Для статистики
    List<Ticket> findByCreatedAtGreaterThanEqualAndCreatedAtLessThan(ZonedDateTime from, ZonedDateTime to);
}