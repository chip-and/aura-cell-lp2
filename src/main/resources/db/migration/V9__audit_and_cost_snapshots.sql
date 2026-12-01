ALTER TABLE `detalle_ventas` ADD COLUMN `costo_unitario` DECIMAL(12,2) NOT NULL DEFAULT 0;

CREATE TABLE IF NOT EXISTS `auditoria` (
    `id_auditoria` BIGINT AUTO_INCREMENT PRIMARY KEY,
    `usuario` VARCHAR(100) NOT NULL,
    `accion` VARCHAR(80) NOT NULL,
    `entidad` VARCHAR(80) NOT NULL,
    `entidad_id` INT,
    `detalle` TEXT,
    `fecha` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    INDEX `idx_auditoria_fecha` (`fecha`),
    INDEX `idx_auditoria_entidad` (`entidad`, `entidad_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
