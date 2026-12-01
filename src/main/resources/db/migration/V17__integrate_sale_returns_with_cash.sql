ALTER TABLE `movimiento_caja`
    ADD COLUMN `id_devolucion` INT NULL,
    ADD COLUMN `id_movimiento_reversado` BIGINT NULL,
    ADD CONSTRAINT `ck_movimiento_caja_origen` CHECK (`origen` IN ('APERTURA', 'VENTA', 'MANUAL', 'DEVOLUCION', 'ANULACION')),
    ADD CONSTRAINT `uk_movimiento_caja_devolucion` UNIQUE (`id_devolucion`),
    ADD CONSTRAINT `uk_movimiento_caja_reversion` UNIQUE (`id_movimiento_reversado`),
    ADD CONSTRAINT `fk_movimiento_caja_devolucion` FOREIGN KEY (`id_devolucion`) REFERENCES `devoluciones` (`id_devolucion`),
    ADD CONSTRAINT `fk_movimiento_caja_reversado` FOREIGN KEY (`id_movimiento_reversado`) REFERENCES `movimiento_caja` (`id_movimiento_caja`);

ALTER TABLE `devoluciones`
    ADD COLUMN `importe_devolucion` DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    ADD COLUMN `importe_reembolsado` DECIMAL(14,2) NOT NULL DEFAULT 0.00,
    ADD COLUMN `metodo_reembolso` VARCHAR(20) NULL,
    ADD CONSTRAINT `ck_devolucion_importes` CHECK (`importe_devolucion` >= 0 AND `importe_reembolsado` >= 0 AND `importe_reembolsado` <= `importe_devolucion`),
    ADD CONSTRAINT `ck_devolucion_metodo_reembolso` CHECK (`metodo_reembolso` IS NULL OR `metodo_reembolso` IN ('EFECTIVO', 'TARJETA', 'TRANSFERENCIA', 'YAPE', 'PLIN', 'CHEQUE', 'OTRO'));
