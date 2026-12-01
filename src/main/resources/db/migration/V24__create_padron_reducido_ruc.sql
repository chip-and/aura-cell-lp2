CREATE TABLE IF NOT EXISTS `padron_reducido_ruc` (
    `ruc` CHAR(11) NOT NULL,
    `razon_social` VARCHAR(255) NOT NULL,
    `estado_contribuyente` VARCHAR(40) DEFAULT NULL,
    `condicion_domicilio` VARCHAR(40) DEFAULT NULL,
    `ubigeo` VARCHAR(10) DEFAULT NULL,
    `tipo_via` VARCHAR(80) DEFAULT NULL,
    `nombre_via` VARCHAR(180) DEFAULT NULL,
    `codigo_zona` VARCHAR(30) DEFAULT NULL,
    `tipo_zona` VARCHAR(80) DEFAULT NULL,
    `numero` VARCHAR(30) DEFAULT NULL,
    `interior` VARCHAR(30) DEFAULT NULL,
    `lote` VARCHAR(30) DEFAULT NULL,
    `departamento` VARCHAR(30) DEFAULT NULL,
    `manzana` VARCHAR(30) DEFAULT NULL,
    `kilometro` VARCHAR(30) DEFAULT NULL,
    PRIMARY KEY (`ruc`),
    KEY `idx_padron_ruc_estado_condicion` (`estado_contribuyente`, `condicion_domicilio`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
