CREATE TABLE IF NOT EXISTS `catalogo_cargos` (
    `id_cargo` INT AUTO_INCREMENT PRIMARY KEY,
    `nombre` VARCHAR(100) NOT NULL,
    `activo` BOOLEAN NOT NULL DEFAULT TRUE,
    `fecha_creacion` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT `uk_catalogo_cargos_nombre` UNIQUE (`nombre`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `catalogo_areas` (
    `id_area` INT AUTO_INCREMENT PRIMARY KEY,
    `nombre` VARCHAR(100) NOT NULL,
    `activo` BOOLEAN NOT NULL DEFAULT TRUE,
    `fecha_creacion` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT `uk_catalogo_areas_nombre` UNIQUE (`nombre`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `catalogo_cargos` (`nombre`)
SELECT DISTINCT TRIM(`cargo`) FROM `trabajadores` WHERE `cargo` IS NOT NULL AND TRIM(`cargo`) <> ''
UNION SELECT 'Vendedor'
UNION SELECT 'Cajero'
UNION SELECT 'Almacenero'
UNION SELECT 'Técnico'
UNION SELECT 'Administrador'
UNION SELECT 'Por definir'
ON DUPLICATE KEY UPDATE `activo` = TRUE;

INSERT INTO `catalogo_areas` (`nombre`)
SELECT DISTINCT TRIM(`area`) FROM `trabajadores` WHERE `area` IS NOT NULL AND TRIM(`area`) <> ''
UNION SELECT 'Ventas'
UNION SELECT 'Almacén'
UNION SELECT 'Administración'
UNION SELECT 'Servicio técnico'
ON DUPLICATE KEY UPDATE `activo` = TRUE;

ALTER TABLE `trabajadores`
    ADD COLUMN `id_cargo` INT NULL,
    ADD COLUMN `id_area` INT NULL,
    ADD COLUMN `fecha_vigencia_sueldo` DATE NULL;

UPDATE `trabajadores` t
JOIN `catalogo_cargos` c ON LOWER(TRIM(t.`cargo`)) = LOWER(c.`nombre`)
SET t.`id_cargo` = c.`id_cargo`;

UPDATE `trabajadores` t
LEFT JOIN `catalogo_cargos` c ON LOWER(TRIM(t.`cargo`)) = LOWER(c.`nombre`)
SET t.`id_cargo` = COALESCE(t.`id_cargo`, c.`id_cargo`)
WHERE t.`id_cargo` IS NULL;

UPDATE `trabajadores` t
JOIN `catalogo_areas` a ON LOWER(TRIM(t.`area`)) = LOWER(a.`nombre`)
SET t.`id_area` = a.`id_area`
WHERE t.`area` IS NOT NULL AND TRIM(t.`area`) <> '';

UPDATE `trabajadores`
SET `cargo` = 'Por definir'
WHERE `cargo` IS NULL OR TRIM(`cargo`) = '';

UPDATE `trabajadores` t
JOIN `catalogo_cargos` c ON LOWER(TRIM(t.`cargo`)) = LOWER(c.`nombre`)
SET t.`id_cargo` = c.`id_cargo`;

UPDATE `trabajadores`
SET `fecha_vigencia_sueldo` = COALESCE(`fecha_contratacion`, CURRENT_DATE())
WHERE `fecha_vigencia_sueldo` IS NULL;

ALTER TABLE `trabajadores`
    MODIFY COLUMN `id_cargo` INT NOT NULL,
    MODIFY COLUMN `fecha_vigencia_sueldo` DATE NOT NULL,
    ADD CONSTRAINT `fk_trabajadores_catalogo_cargo` FOREIGN KEY (`id_cargo`) REFERENCES `catalogo_cargos` (`id_cargo`),
    ADD CONSTRAINT `fk_trabajadores_catalogo_area` FOREIGN KEY (`id_area`) REFERENCES `catalogo_areas` (`id_area`),
    ADD INDEX `idx_trabajadores_catalogo_area` (`id_area`);

CREATE TABLE IF NOT EXISTS `historial_sueldo_trabajador` (
    `id_historial_sueldo` INT AUTO_INCREMENT PRIMARY KEY,
    `id_trabajador` INT NOT NULL,
    `sueldo` DECIMAL(12,2) NOT NULL,
    `fecha_vigencia` DATE NOT NULL,
    `motivo` VARCHAR(250) NOT NULL,
    `id_usuario_registra` INT NULL,
    `fecha_registro` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT `uk_historial_sueldo_fecha` UNIQUE (`id_trabajador`, `fecha_vigencia`),
    CONSTRAINT `ck_historial_sueldo_no_negativo` CHECK (`sueldo` >= 0),
    CONSTRAINT `fk_historial_sueldo_trabajador` FOREIGN KEY (`id_trabajador`) REFERENCES `trabajadores` (`id_trabajador`),
    CONSTRAINT `fk_historial_sueldo_usuario` FOREIGN KEY (`id_usuario_registra`) REFERENCES `usuarios` (`id_usuario`),
    INDEX `idx_historial_sueldo_vigencia` (`id_trabajador`, `fecha_vigencia`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `historial_sueldo_trabajador` (`id_trabajador`, `sueldo`, `fecha_vigencia`, `motivo`, `id_usuario_registra`)
SELECT `id_trabajador`, `sueldo`, `fecha_vigencia_sueldo`, 'Sueldo inicial migrado', NULL
FROM `trabajadores`
ON DUPLICATE KEY UPDATE `sueldo` = VALUES(`sueldo`);
