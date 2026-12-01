CREATE TABLE IF NOT EXISTS `concepto_detalle_planilla` (
    `id_concepto_detalle_planilla` INT AUTO_INCREMENT PRIMARY KEY,
    `id_detalle_planilla` INT NOT NULL,
    `tipo` VARCHAR(20) NOT NULL,
    `descripcion` VARCHAR(120) NOT NULL,
    `monto` DECIMAL(12,2) NOT NULL,
    `fecha_registro` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT `ck_concepto_detalle_planilla_tipo` CHECK (`tipo` IN ('BONIFICACION', 'DESCUENTO')),
    CONSTRAINT `ck_concepto_detalle_planilla_monto` CHECK (`monto` > 0),
    CONSTRAINT `fk_concepto_detalle_planilla_detalle` FOREIGN KEY (`id_detalle_planilla`)
        REFERENCES `detalle_planilla` (`id_detalle_planilla`) ON DELETE CASCADE,
    INDEX `idx_concepto_detalle_planilla_detalle` (`id_detalle_planilla`, `tipo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Conserva los importes previos mostrando que el detalle original no se registró.
INSERT INTO `concepto_detalle_planilla` (`id_detalle_planilla`, `tipo`, `descripcion`, `monto`)
SELECT `id_detalle_planilla`, 'BONIFICACION', 'Bonificación registrada anteriormente', `bonificaciones`
FROM `detalle_planilla`
WHERE `bonificaciones` > 0;

INSERT INTO `concepto_detalle_planilla` (`id_detalle_planilla`, `tipo`, `descripcion`, `monto`)
SELECT `id_detalle_planilla`, 'DESCUENTO', 'Descuento registrado anteriormente', `descuentos`
FROM `detalle_planilla`
WHERE `descuentos` > 0;
