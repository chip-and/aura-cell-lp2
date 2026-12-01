ALTER TABLE `comprobante`
    MODIFY COLUMN `igv` DECIMAL(12,2) DEFAULT 0,
    MODIFY COLUMN `importe` DECIMAL(12,2) DEFAULT 0;

ALTER TABLE `venta`
    MODIFY COLUMN `total` DECIMAL(12,2),
    MODIFY COLUMN `igv` DECIMAL(12,2);

ALTER TABLE `detalle_ventas`
    MODIFY COLUMN `precio_unitario` DECIMAL(12,2) NOT NULL,
    MODIFY COLUMN `subtotal` DECIMAL(12,2);

ALTER TABLE `detalle_devoluciones`
    MODIFY COLUMN `precio_unitario` DECIMAL(12,2) NOT NULL;
