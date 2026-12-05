package com.deliciasperuanas.backend.repository;

import com.deliciasperuanas.backend.entity.ReclamoCliente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReclamoClienteRepository extends JpaRepository<ReclamoCliente,Long> {
    List<ReclamoCliente> findByUsuarioReportaIgnoreCaseOrderByFechaRegistroDesc(String correo);
    List<ReclamoCliente> findAllByOrderByFechaRegistroDesc();
}
