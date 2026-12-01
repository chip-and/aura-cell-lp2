ALTER TABLE `usuarios`
    MODIFY COLUMN `rol` VARCHAR(20) NOT NULL DEFAULT 'VENDEDOR';

CREATE TABLE IF NOT EXISTS `reparaciones` (
    `id_reparacion` BIGINT NOT NULL AUTO_INCREMENT,
    `codigo` VARCHAR(24) NULL,
    `id_cliente` INT NOT NULL,
    `id_tecnico` INT NULL,
    `creado_por` INT NOT NULL,
    `tipo_equipo` VARCHAR(80) NOT NULL,
    `marca` VARCHAR(80) NULL,
    `modelo` VARCHAR(120) NULL,
    `accesorios_entregados` VARCHAR(500) NULL,
    `falla_reportada` TEXT NOT NULL,
    `tipo_atencion` VARCHAR(16) NOT NULL DEFAULT 'REPARACION',
    `referencia_garantia` VARCHAR(100) NULL,
    `decision_garantia` VARCHAR(16) NOT NULL DEFAULT 'NO_APLICA',
    `diagnostico` TEXT NULL,
    `trabajo_realizado` TEXT NULL,
    `repuestos_usados` TEXT NULL,
    `estado` VARCHAR(30) NOT NULL DEFAULT 'RECIBIDA',
    `prioridad` VARCHAR(16) NOT NULL DEFAULT 'NORMAL',
    `costo_estimado` DECIMAL(12,2) NULL,
    `costo_final` DECIMAL(12,2) NULL,
    `fecha_ingreso` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `fecha_prometida` DATE NULL,
    `fecha_lista` DATETIME(6) NULL,
    `fecha_entrega` DATETIME(6) NULL,
    `fecha_actualizacion` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id_reparacion`),
    UNIQUE KEY `uk_reparaciones_codigo` (`codigo`),
    KEY `idx_reparaciones_estado_fecha` (`estado`, `fecha_ingreso`),
    KEY `idx_reparaciones_tecnico_estado` (`id_tecnico`, `estado`),
    CONSTRAINT `fk_reparaciones_cliente` FOREIGN KEY (`id_cliente`) REFERENCES `clientes` (`id_cliente`),
    CONSTRAINT `fk_reparaciones_tecnico` FOREIGN KEY (`id_tecnico`) REFERENCES `usuarios` (`id_usuario`),
    CONSTRAINT `fk_reparaciones_creado_por` FOREIGN KEY (`creado_por`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `reparacion_historial` (
    `id_historial` BIGINT NOT NULL AUTO_INCREMENT,
    `id_reparacion` BIGINT NOT NULL,
    `id_usuario` INT NULL,
    `estado_anterior` VARCHAR(30) NULL,
    `estado_nuevo` VARCHAR(30) NOT NULL,
    `detalle` TEXT NULL,
    `fecha` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (`id_historial`),
    KEY `idx_reparacion_historial_fecha` (`id_reparacion`, `fecha`),
    CONSTRAINT `fk_reparacion_historial_reparacion` FOREIGN KEY (`id_reparacion`) REFERENCES `reparaciones` (`id_reparacion`),
    CONSTRAINT `fk_reparacion_historial_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
