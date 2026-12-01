-- MIGRACION PARA LA RAMA feature/semana14-ciclo-vida-incidentes
-- Solo agrega historial de gestion. No borra ni altera tickets existentes.
USE delicias_s14;
CREATE TABLE IF NOT EXISTS historial_ticket (
 id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
 ticket_id BIGINT NOT NULL,
 fecha DATETIME(6) NOT NULL,
 estado_anterior VARCHAR(40) NOT NULL,
 estado_nuevo VARCHAR(40) NOT NULL,
 responsable VARCHAR(100) NOT NULL,
 observacion VARCHAR(3000) NOT NULL,
 actualizado_por VARCHAR(150) NOT NULL,
 INDEX idx_historial_ticket (ticket_id),
 CONSTRAINT fk_historial_ticket FOREIGN KEY (ticket_id) REFERENCES ticket(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
