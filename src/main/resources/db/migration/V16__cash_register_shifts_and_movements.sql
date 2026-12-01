ALTER TABLE `venta`
    ADD COLUMN `metodo_pago` VARCHAR(20) NULL;

CREATE TABLE `caja_turno` (
    `id_caja_turno` INT AUTO_INCREMENT PRIMARY KEY,
    `fecha_apertura` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `id_usuario_apertura` INT NOT NULL,
    `fecha_cierre` DATETIME(6) NULL,
    `id_usuario_cierre` INT NULL,
    `estado` VARCHAR(20) NOT NULL DEFAULT 'ABIERTA',
    `turno_abierto_unico` TINYINT GENERATED ALWAYS AS (CASE WHEN `estado` = 'ABIERTA' THEN 1 ELSE NULL END) STORED,
    `observaciones_apertura` VARCHAR(500) NULL,
    `observaciones_cierre` VARCHAR(500) NULL,
    CONSTRAINT `uk_caja_turno_abierto` UNIQUE (`turno_abierto_unico`),
    CONSTRAINT `ck_caja_turno_estado` CHECK (`estado` IN ('ABIERTA', 'CERRADA')),
    CONSTRAINT `fk_caja_turno_usuario_apertura` FOREIGN KEY (`id_usuario_apertura`) REFERENCES `usuarios` (`id_usuario`),
    CONSTRAINT `fk_caja_turno_usuario_cierre` FOREIGN KEY (`id_usuario_cierre`) REFERENCES `usuarios` (`id_usuario`),
    INDEX `idx_caja_turno_fecha_estado` (`fecha_apertura`, `estado`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `movimiento_caja` (
    `id_movimiento_caja` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `id_caja_turno` INT NOT NULL,
    `id_usuario` INT NOT NULL,
    `tipo` VARCHAR(20) NOT NULL,
    `origen` VARCHAR(20) NOT NULL,
    `metodo_pago` VARCHAR(20) NOT NULL,
    `moneda` VARCHAR(3) NOT NULL,
    `monto` DECIMAL(14,2) NOT NULL,
    `concepto` VARCHAR(180) NOT NULL,
    `id_venta` INT NULL,
    `fecha_registro` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT `ck_movimiento_caja_tipo` CHECK (`tipo` IN ('INGRESO', 'EGRESO')),
    CONSTRAINT `ck_movimiento_caja_metodo` CHECK (`metodo_pago` IN ('EFECTIVO', 'TARJETA', 'TRANSFERENCIA', 'YAPE', 'PLIN', 'CHEQUE', 'OTRO')),
    CONSTRAINT `ck_movimiento_caja_moneda` CHECK (`moneda` IN ('PEN', 'USD')),
    CONSTRAINT `ck_movimiento_caja_monto` CHECK (`monto` > 0),
    CONSTRAINT `uk_movimiento_caja_venta` UNIQUE (`id_venta`),
    CONSTRAINT `fk_movimiento_caja_turno` FOREIGN KEY (`id_caja_turno`) REFERENCES `caja_turno` (`id_caja_turno`),
    CONSTRAINT `fk_movimiento_caja_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`),
    CONSTRAINT `fk_movimiento_caja_venta` FOREIGN KEY (`id_venta`) REFERENCES `venta` (`idventa`),
    INDEX `idx_movimiento_caja_turno_fecha` (`id_caja_turno`, `fecha_registro`),
    INDEX `idx_movimiento_caja_tipo_metodo_moneda` (`tipo`, `metodo_pago`, `moneda`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `cierre_caja_moneda` (
    `id_cierre_caja_moneda` INT AUTO_INCREMENT PRIMARY KEY,
    `id_caja_turno` INT NOT NULL,
    `moneda` VARCHAR(3) NOT NULL,
    `efectivo_esperado` DECIMAL(14,2) NOT NULL,
    `efectivo_contado` DECIMAL(14,2) NOT NULL,
    `diferencia` DECIMAL(14,2) NOT NULL,
    CONSTRAINT `uk_cierre_caja_turno_moneda` UNIQUE (`id_caja_turno`, `moneda`),
    CONSTRAINT `ck_cierre_caja_moneda` CHECK (`moneda` IN ('PEN', 'USD')),
    CONSTRAINT `ck_cierre_caja_importes` CHECK (`efectivo_esperado` >= 0 AND `efectivo_contado` >= 0),
    CONSTRAINT `fk_cierre_caja_turno` FOREIGN KEY (`id_caja_turno`) REFERENCES `caja_turno` (`id_caja_turno`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
