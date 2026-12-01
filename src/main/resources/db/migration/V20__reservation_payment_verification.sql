ALTER TABLE `solicitudes_reserva`
    ADD COLUMN `monto_estimado` DECIMAL(12,2) DEFAULT NULL,
    ADD COLUMN `monto_esperado` DECIMAL(12,2) DEFAULT NULL,
    ADD COLUMN `monto_pagado` DECIMAL(12,2) DEFAULT NULL,
    ADD COLUMN `metodo_pago` VARCHAR(20) DEFAULT NULL,
    ADD COLUMN `referencia_pago` VARCHAR(100) DEFAULT NULL,
    ADD COLUMN `pago_verificado_por` VARCHAR(50) DEFAULT NULL,
    ADD COLUMN `fecha_pago_verificada` DATETIME DEFAULT NULL;
