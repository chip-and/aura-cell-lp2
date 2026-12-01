CREATE TABLE IF NOT EXISTS `planillas` (
    `id_planilla` INT AUTO_INCREMENT PRIMARY KEY,
    `periodo_anio` SMALLINT NOT NULL,
    `periodo_mes` TINYINT NOT NULL,
    `estado` VARCHAR(20) NOT NULL DEFAULT 'BORRADOR',
    `total_sueldo_base` DECIMAL(14,2) NOT NULL DEFAULT 0,
    `total_bonificaciones` DECIMAL(14,2) NOT NULL DEFAULT 0,
    `total_descuentos` DECIMAL(14,2) NOT NULL DEFAULT 0,
    `total_neto` DECIMAL(14,2) NOT NULL DEFAULT 0,
    `observaciones` VARCHAR(500) NULL,
    `id_usuario_creador` INT NOT NULL,
    `id_usuario_aprobador` INT NULL,
    `fecha_creacion` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `fecha_aprobacion` DATETIME(6) NULL,
    `fecha_pago_completo` DATETIME(6) NULL,
    CONSTRAINT `uk_planillas_periodo` UNIQUE (`periodo_anio`, `periodo_mes`),
    CONSTRAINT `ck_planillas_mes` CHECK (`periodo_mes` BETWEEN 1 AND 12),
    CONSTRAINT `fk_planillas_creador` FOREIGN KEY (`id_usuario_creador`) REFERENCES `usuarios` (`id_usuario`),
    CONSTRAINT `fk_planillas_aprobador` FOREIGN KEY (`id_usuario_aprobador`) REFERENCES `usuarios` (`id_usuario`),
    INDEX `idx_planillas_periodo_estado` (`periodo_anio`, `periodo_mes`, `estado`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `detalle_planilla` (
    `id_detalle_planilla` INT AUTO_INCREMENT PRIMARY KEY,
    `id_planilla` INT NOT NULL,
    `id_trabajador` INT NOT NULL,
    `nombre_trabajador` VARCHAR(205) NOT NULL,
    `documento_trabajador` VARCHAR(20) NOT NULL,
    `cargo` VARCHAR(100) NOT NULL,
    `sueldo_base` DECIMAL(12,2) NOT NULL,
    `bonificaciones` DECIMAL(12,2) NOT NULL DEFAULT 0,
    `descuentos` DECIMAL(12,2) NOT NULL DEFAULT 0,
    `neto_pagar` DECIMAL(12,2) NOT NULL,
    `monto_pagado` DECIMAL(12,2) NOT NULL DEFAULT 0,
    `observaciones` VARCHAR(500) NULL,
    CONSTRAINT `uk_detalle_planilla_trabajador` UNIQUE (`id_planilla`, `id_trabajador`),
    CONSTRAINT `ck_detalle_planilla_importes` CHECK (`sueldo_base` >= 0 AND `bonificaciones` >= 0 AND `descuentos` >= 0 AND `neto_pagar` >= 0 AND `monto_pagado` >= 0),
    CONSTRAINT `fk_detalle_planilla_planilla` FOREIGN KEY (`id_planilla`) REFERENCES `planillas` (`id_planilla`),
    CONSTRAINT `fk_detalle_planilla_trabajador` FOREIGN KEY (`id_trabajador`) REFERENCES `trabajadores` (`id_trabajador`),
    INDEX `idx_detalle_planilla_trabajador` (`id_trabajador`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `pago_planilla` (
    `id_pago_planilla` INT AUTO_INCREMENT PRIMARY KEY,
    `id_detalle_planilla` INT NOT NULL,
    `id_usuario_registra` INT NOT NULL,
    `fecha_pago` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `monto` DECIMAL(12,2) NOT NULL,
    `metodo_pago` VARCHAR(20) NOT NULL,
    `referencia` VARCHAR(100) NULL,
    `observaciones` VARCHAR(250) NULL,
    `fecha_registro` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT `ck_pago_planilla_monto` CHECK (`monto` > 0),
    CONSTRAINT `fk_pago_planilla_detalle` FOREIGN KEY (`id_detalle_planilla`) REFERENCES `detalle_planilla` (`id_detalle_planilla`),
    CONSTRAINT `fk_pago_planilla_usuario` FOREIGN KEY (`id_usuario_registra`) REFERENCES `usuarios` (`id_usuario`),
    INDEX `idx_pago_planilla_fecha` (`fecha_pago`),
    INDEX `idx_pago_planilla_detalle` (`id_detalle_planilla`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
