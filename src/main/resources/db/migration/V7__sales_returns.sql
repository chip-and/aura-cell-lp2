CREATE TABLE IF NOT EXISTS `devoluciones` (
    `id_devolucion` INT AUTO_INCREMENT PRIMARY KEY,
    `id_venta` INT NOT NULL,
    `motivo` VARCHAR(500) NOT NULL,
    `usuario` VARCHAR(100),
    `fecha` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT `fk_devolucion_venta` FOREIGN KEY (`id_venta`) REFERENCES `venta` (`idventa`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `detalle_devoluciones` (
    `id_detalle_devolucion` INT AUTO_INCREMENT PRIMARY KEY,
    `id_devolucion` INT NOT NULL,
    `id_detalle_venta` INT NOT NULL,
    `cantidad` INT NOT NULL,
    `precio_unitario` DOUBLE NOT NULL,
    CONSTRAINT `fk_detalle_devolucion_devolucion` FOREIGN KEY (`id_devolucion`) REFERENCES `devoluciones` (`id_devolucion`),
    CONSTRAINT `fk_detalle_devolucion_venta` FOREIGN KEY (`id_detalle_venta`) REFERENCES `detalle_ventas` (`iddetalle`),
    CONSTRAINT `ck_detalle_devolucion_cantidad` CHECK (`cantidad` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX `idx_devolucion_venta_fecha` ON `devoluciones` (`id_venta`, `fecha`);
CREATE INDEX `idx_detalle_devolucion_venta` ON `detalle_devoluciones` (`id_detalle_venta`);
