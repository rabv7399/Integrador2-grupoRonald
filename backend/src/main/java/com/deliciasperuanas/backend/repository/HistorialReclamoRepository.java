package com.deliciasperuanas.backend.repository;

import com.deliciasperuanas.backend.entity.HistorialReclamo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface HistorialReclamoRepository extends JpaRepository<HistorialReclamo,Long> {
    List<HistorialReclamo> findByReclamo_IdOrderByIdAsc(Long reclamoId);
}
