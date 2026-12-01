ALTER TABLE `reparaciones`
    ADD COLUMN `id_venta_garantia` INT NULL,
    ADD KEY `idx_reparaciones_venta_garantia` (`id_venta_garantia`),
    ADD CONSTRAINT `fk_reparaciones_venta_garantia`
        FOREIGN KEY (`id_venta_garantia`) REFERENCES `venta` (`idventa`);
