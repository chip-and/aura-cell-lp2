-- The entities persist Java enums as strings; use VARCHAR columns for all of them.
ALTER TABLE `usuarios`
    MODIFY COLUMN `rol` VARCHAR(20) NOT NULL DEFAULT 'VENDEDOR';

ALTER TABLE `compras`
    MODIFY COLUMN `estado` VARCHAR(20) NOT NULL DEFAULT 'REGISTRADA';

ALTER TABLE `pedidos`
    MODIFY COLUMN `estado` VARCHAR(20) NOT NULL DEFAULT 'PENDIENTE',
    MODIFY COLUMN `metodo_pago` VARCHAR(20) NULL;

ALTER TABLE `movimientos_inventario`
    MODIFY COLUMN `tipo_movimiento` VARCHAR(20) NOT NULL,
    MODIFY COLUMN `origen` VARCHAR(20) NOT NULL;

ALTER TABLE `configuracion`
    MODIFY COLUMN `tipo` VARCHAR(20) NOT NULL;
