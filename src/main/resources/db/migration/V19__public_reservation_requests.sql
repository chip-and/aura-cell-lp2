CREATE TABLE `solicitudes_reserva` (
    `id_solicitud` INT NOT NULL AUTO_INCREMENT,
    `codigo_solicitud` VARCHAR(40) NOT NULL,
    `nombre_cliente` VARCHAR(120) NOT NULL,
    `telefono` VARCHAR(20) NOT NULL,
    `email` VARCHAR(150) DEFAULT NULL,
    `id_celular` INT NOT NULL,
    `cantidad` INT NOT NULL,
    `comentario` VARCHAR(500) DEFAULT NULL,
    `acepta_contacto` BOOLEAN NOT NULL DEFAULT TRUE,
    `estado` VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    `fecha_solicitud` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    `fecha_actualizacion` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (`id_solicitud`),
    UNIQUE KEY `uk_solicitudes_reserva_codigo` (`codigo_solicitud`),
    KEY `idx_solicitudes_reserva_estado_fecha` (`estado`, `fecha_solicitud`),
    KEY `idx_solicitudes_reserva_telefono_fecha` (`telefono`, `fecha_solicitud`),
    CONSTRAINT `fk_solicitudes_reserva_celular`
        FOREIGN KEY (`id_celular`) REFERENCES `celulares` (`id_celular`) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
