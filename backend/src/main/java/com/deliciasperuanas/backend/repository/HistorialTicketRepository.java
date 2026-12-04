package com.deliciasperuanas.backend.repository;

import com.deliciasperuanas.backend.entity.HistorialTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HistorialTicketRepository extends JpaRepository<HistorialTicket,Long> {
    List<HistorialTicket> findByTicket_IdOrderByIdAsc(Long ticketId);
}
