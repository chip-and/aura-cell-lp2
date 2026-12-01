ALTER TABLE `venta`
    ADD COLUMN `fecha_garantia_hasta` DATE NULL;

UPDATE `venta`
SET `fecha_garantia_hasta` = DATE(`fecha`) + INTERVAL 5 DAY
WHERE `fecha` IS NOT NULL;
