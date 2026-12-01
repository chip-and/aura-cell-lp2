ALTER TABLE `solicitudes_reserva`
    ADD COLUMN `fecha_expiracion` DATETIME DEFAULT NULL,
    ADD COLUMN `fecha_pago_reportado` DATETIME DEFAULT NULL,
    ADD COLUMN `tarjeta_ultimos4` CHAR(4) DEFAULT NULL,
    ADD KEY `idx_solicitudes_reserva_estado_expiracion` (`estado`, `fecha_expiracion`);

UPDATE `solicitudes_reserva`
SET `fecha_expiracion` = DATE_ADD(`fecha_solicitud`, INTERVAL 5 HOUR),
    `monto_esperado` = COALESCE(`monto_esperado`, `monto_estimado`);

UPDATE `solicitudes_reserva`
SET `estado` = CASE
    WHEN `fecha_expiracion` <= CURRENT_TIMESTAMP THEN 'VENCIDA'
    ELSE 'PENDIENTE_PAGO'
END
WHERE `estado` = 'PENDIENTE';

UPDATE `solicitudes_reserva`
SET `estado` = 'VENCIDA'
WHERE `estado` = 'PENDIENTE_PAGO'
  AND `fecha_expiracion` <= CURRENT_TIMESTAMP;
