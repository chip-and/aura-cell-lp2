-- Completa el esquema anterior y conserva los datos existentes.
SET FOREIGN_KEY_CHECKS = 0;

-- Unifica el nombre de la tabla de categorías usado por las entidades.
SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'categoria') > 0
    AND (SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = DATABASE() AND table_name = 'categorias') = 0,
    'RENAME TABLE `categoria` TO `categorias`', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
CREATE TABLE IF NOT EXISTS `categorias` (
    `id_categoria` INT AUTO_INCREMENT PRIMARY KEY, `nombre` VARCHAR(100) NOT NULL UNIQUE,
    `descripcion` VARCHAR(255), `activo` BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'categorias' AND column_name = 'estado') > 0
    AND (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'categorias' AND column_name = 'activo') = 0,
    'ALTER TABLE `categorias` CHANGE COLUMN `estado` `activo` BOOLEAN DEFAULT TRUE', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

-- Alinea el nombre de estado de marca.
SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'marcas' AND column_name = 'estado') > 0
    AND (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'marcas' AND column_name = 'activo') = 0,
    'ALTER TABLE `marcas` CHANGE COLUMN `estado` `activo` BOOLEAN DEFAULT TRUE', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
ALTER TABLE `marcas` MODIFY COLUMN `nombre` VARCHAR(100) NOT NULL;

ALTER TABLE `categorias` MODIFY COLUMN `nombre` VARCHAR(100) NOT NULL;

-- Los productos ahora guardan por separado costo y precio de venta.
SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = DATABASE() AND table_name = 'producto' AND column_name = 'precio_venta') = 0,
    'ALTER TABLE `producto` ADD COLUMN `precio_venta` DOUBLE NOT NULL DEFAULT 0', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
UPDATE `producto` SET `precio_venta` = COALESCE(`ultimo_precio_compra`, 0) WHERE `precio_venta` = 0;

CREATE OR REPLACE VIEW `vista_productos` AS
SELECT p.`idproducto`, p.`codigo`, p.`nombre`, um.`simbolo` AS `unidad_medida`,
       m.`nombre` AS `nombremarca`, c.`nombre` AS `nombrecategoria`, pr.`nombre` AS `nombrepresentacion`,
       p.`cantidad_total`, p.`stock_minimo`, p.`ultimo_precio_compra`, p.`precio_venta`
FROM `producto` p
LEFT JOIN `marcas` m ON p.`idmarca`=m.`id_marca`
LEFT JOIN `categorias` c ON p.`idcategoria`=c.`id_categoria`
LEFT JOIN `presentaciones` pr ON p.`idpresentacion`=pr.`id_presentacion`
LEFT JOIN `unidades_medida` um ON p.`idunidad_medida`=um.`id_unidad_medida`
WHERE p.`activo`=TRUE;

CREATE OR REPLACE VIEW `vw_productos_venta` AS
SELECT p.`idproducto`, p.`codigo`, p.`nombre`, um.`simbolo` AS `unidad_medida`,
       m.`nombre` AS `nombremarca`, c.`nombre` AS `nombrecategoria`, pr.`nombre` AS `nombrepresentacion`,
       p.`cantidad_total`, p.`precio_venta`
FROM `producto` p
LEFT JOIN `marcas` m ON p.`idmarca`=m.`id_marca`
LEFT JOIN `categorias` c ON p.`idcategoria`=c.`id_categoria`
LEFT JOIN `presentaciones` pr ON p.`idpresentacion`=pr.`id_presentacion`
LEFT JOIN `unidades_medida` um ON p.`idunidad_medida`=um.`id_unidad_medida`
WHERE p.`activo`=TRUE;

-- Renombra columnas antiguas de celulares cuando vienen del esquema inicial.
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='celulares' AND column_name='idCategoria')>0 AND (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='celulares' AND column_name='id_categoria')=0, 'ALTER TABLE `celulares` CHANGE COLUMN `idCategoria` `id_categoria` INT NOT NULL', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='celulares' AND column_name='precioCompra')>0 AND (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='celulares' AND column_name='precio_compra')=0, 'ALTER TABLE `celulares` CHANGE COLUMN `precioCompra` `precio_compra` DECIMAL(10,2)', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='celulares' AND column_name='precioVenta')>0 AND (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='celulares' AND column_name='precio_venta')=0, 'ALTER TABLE `celulares` CHANGE COLUMN `precioVenta` `precio_venta` DECIMAL(10,2) NOT NULL DEFAULT 0', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

UPDATE `celulares` SET `camara_trasera_mp` = CAST(SUBSTRING_INDEX(CAST(`camara_trasera_mp` AS CHAR), '+', 1) AS DECIMAL(4,1)) WHERE CAST(`camara_trasera_mp` AS CHAR) LIKE '%+%';
UPDATE `celulares` SET `ram_gb` = 0 WHERE `ram_gb` IS NULL;
UPDATE `celulares` SET `almacenamiento_gb` = 0 WHERE `almacenamiento_gb` IS NULL;
UPDATE `celulares` SET `precio_venta` = 0 WHERE `precio_venta` IS NULL;
ALTER TABLE `celulares`
    MODIFY COLUMN `modelo` VARCHAR(150) NOT NULL,
    MODIFY COLUMN `precio_venta` DECIMAL(10,2) NOT NULL DEFAULT 0,
    MODIFY COLUMN `descripcion` TEXT,
    MODIFY COLUMN `resolucion` VARCHAR(50),
    MODIFY COLUMN `ram_gb` INT NOT NULL DEFAULT 0,
    MODIFY COLUMN `almacenamiento_gb` INT NOT NULL DEFAULT 0,
    MODIFY COLUMN `camara_trasera_mp` DECIMAL(4,1),
    MODIFY COLUMN `camara_frontal_mp` DECIMAL(4,1),
    MODIFY COLUMN `peso_gramos` INT,
    MODIFY COLUMN `conectividad` VARCHAR(200),
    MODIFY COLUMN `imagen_principal` VARCHAR(500),
    MODIFY COLUMN `imagenes_adicionales` TEXT;

-- Alinea pedidos y sus detalles con las entidades actuales.
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='id_pedidoc')>0 AND (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='id_pedido')=0, 'ALTER TABLE `pedidos` CHANGE COLUMN `id_pedidoc` `id_pedido` INT NOT NULL AUTO_INCREMENT', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='numero_pedidoc')>0 AND (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='numero_pedido')=0, 'ALTER TABLE `pedidos` CHANGE COLUMN `numero_pedidoc` `numero_pedido` VARCHAR(40) NOT NULL', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='metodoPago')>0 AND (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='metodo_pago')=0, 'ALTER TABLE `pedidos` CHANGE COLUMN `metodoPago` `metodo_pago` ENUM(''EFECTIVO'',''TARJETA_CREDITO'',''TARJETA_DEBITO'',''TRANSFERENCIA'',''YAPE'',''PLIN'',''OTRO'') NULL', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='direccionEnvio')>0 AND (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='direccion_envio')=0, 'ALTER TABLE `pedidos` CHANGE COLUMN `direccionEnvio` `direccion_envio` TEXT', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='referenciaEnvio')>0 AND (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='referencia_envio')=0, 'ALTER TABLE `pedidos` CHANGE COLUMN `referenciaEnvio` `referencia_envio` VARCHAR(200)', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='telefonoContacto')>0 AND (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='telefono_contacto')=0, 'ALTER TABLE `pedidos` CHANGE COLUMN `telefonoContacto` `telefono_contacto` VARCHAR(20)', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='fechaPedidoc')>0 AND (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='fecha_pedido')=0, 'ALTER TABLE `pedidos` CHANGE COLUMN `fechaPedidoc` `fecha_pedido` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='fechaConfirmacion')>0 AND (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='fecha_confirmacion')=0, 'ALTER TABLE `pedidos` CHANGE COLUMN `fechaConfirmacion` `fecha_confirmacion` DATETIME(6)', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='fechaEnvio')>0 AND (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='fecha_envio')=0, 'ALTER TABLE `pedidos` CHANGE COLUMN `fechaEnvio` `fecha_envio` DATETIME(6)', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='fechaEntrega')>0 AND (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='fecha_entrega')=0, 'ALTER TABLE `pedidos` CHANGE COLUMN `fechaEntrega` `fecha_entrega` DATETIME(6)', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='fechaActualizacion')>0 AND (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='pedidos' AND column_name='fecha_actualizacion')=0, 'ALTER TABLE `pedidos` CHANGE COLUMN `fechaActualizacion` `fecha_actualizacion` DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6)', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
ALTER TABLE `pedidos` MODIFY COLUMN `numero_pedido` VARCHAR(40) NOT NULL, MODIFY COLUMN `direccion_envio` TEXT;

SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='detalle_pedidos' AND column_name='id')>0 AND (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='detalle_pedidos' AND column_name='id_detalle')=0, 'ALTER TABLE `detalle_pedidos` CHANGE COLUMN `id` `id_detalle` INT NOT NULL AUTO_INCREMENT', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='detalle_pedidos' AND column_name='id_pedidoc')>0 AND (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='detalle_pedidos' AND column_name='id_pedido')=0, 'ALTER TABLE `detalle_pedidos` CHANGE COLUMN `id_pedidoc` `id_pedido` INT NOT NULL', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='detalle_pedidos' AND column_name='precioUnitario')>0 AND (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='detalle_pedidos' AND column_name='precio_unitario')=0, 'ALTER TABLE `detalle_pedidos` CHANGE COLUMN `precioUnitario` `precio_unitario` DECIMAL(10,2) NOT NULL', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='detalle_pedidos' AND column_name='descuento')=0, 'ALTER TABLE `detalle_pedidos` ADD COLUMN `descuento` DECIMAL(10,2) NOT NULL DEFAULT 0', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='detalle_pedidos' AND column_name='idproducto')>0,
    'UPDATE `detalle_pedidos` d JOIN `celulares` c ON c.`id_celular`=d.`idproducto` SET d.`id_celular`=c.`id_celular` WHERE d.`id_celular` IS NULL',
    'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

-- La numeración de comprobantes es única dentro de su serie.
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema=DATABASE() AND table_name='comprobante' AND index_name='numero' AND non_unique=0)>0, 'ALTER TABLE `comprobante` DROP INDEX `numero`', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema=DATABASE() AND table_name='comprobante' AND index_name='uk_comprobante_serie_numero')=0, 'ALTER TABLE `comprobante` ADD CONSTRAINT `uk_comprobante_serie_numero` UNIQUE (`idserie`,`numero`)', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

-- Proveedores y compras.
CREATE TABLE IF NOT EXISTS `proveedores` (
    `id_proveedor` INT AUTO_INCREMENT PRIMARY KEY, `empresa` VARCHAR(150) NOT NULL, `contacto` VARCHAR(120),
    `tipo_documento` VARCHAR(30) DEFAULT 'RUC', `documento` VARCHAR(20) NOT NULL UNIQUE, `categoria` VARCHAR(100),
    `telefono` VARCHAR(20), `email` VARCHAR(150), `direccion` VARCHAR(255), `distrito` VARCHAR(100),
    `provincia` VARCHAR(100), `departamento` VARCHAR(100), `activo` BOOLEAN NOT NULL DEFAULT TRUE,
    `fecha_creacion` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `compras` (
    `id_compra` INT AUTO_INCREMENT PRIMARY KEY, `numero_compra` VARCHAR(40) NOT NULL UNIQUE,
    `id_proveedor` INT NOT NULL, `estado` ENUM('REGISTRADA','ANULADA') NOT NULL DEFAULT 'REGISTRADA',
    `subtotal` DECIMAL(12,2) NOT NULL DEFAULT 0, `igv` DECIMAL(12,2) NOT NULL DEFAULT 0,
    `total` DECIMAL(12,2) NOT NULL DEFAULT 0, `observaciones` VARCHAR(500),
    `fecha_compra` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    FOREIGN KEY (`id_proveedor`) REFERENCES `proveedores`(`id_proveedor`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `detalle_compras` (
    `id_detalle_compra` INT AUTO_INCREMENT PRIMARY KEY, `id_compra` INT NOT NULL, `id_producto` INT NOT NULL,
    `cantidad` INT NOT NULL, `precio_unitario` DECIMAL(12,2) NOT NULL, `subtotal` DECIMAL(12,2) NOT NULL,
    FOREIGN KEY (`id_compra`) REFERENCES `compras`(`id_compra`) ON DELETE CASCADE,
    FOREIGN KEY (`id_producto`) REFERENCES `producto`(`idproducto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Notas de débito y conceptos adicionales.
CREATE TABLE IF NOT EXISTS `nota_debito` (
    `id_nota_debito` INT AUTO_INCREMENT PRIMARY KEY, `serie` VARCHAR(4) NOT NULL, `numero` VARCHAR(8) NOT NULL,
    `id_comprobante_origen` INT NOT NULL, `motivo` VARCHAR(250) NOT NULL, `moneda` VARCHAR(10) NOT NULL,
    `subtotal` DECIMAL(12,2) NOT NULL, `igv` DECIMAL(12,2) NOT NULL, `importe_total` DECIMAL(12,2) NOT NULL,
    `fecha_emision` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6), `estado` BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT `uk_nota_debito_serie_numero` UNIQUE (`serie`,`numero`),
    CONSTRAINT `fk_nota_debito_comprobante_origen` FOREIGN KEY (`id_comprobante_origen`) REFERENCES `comprobante`(`idcomprobante`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE TABLE IF NOT EXISTS `detalle_nota_debito` (
    `id_detalle_nota_debito` INT AUTO_INCREMENT PRIMARY KEY, `id_nota_debito` INT NOT NULL,
    `descripcion` VARCHAR(250) NOT NULL, `cantidad` INT NOT NULL, `precio_unitario` DECIMAL(12,2) NOT NULL,
    `subtotal` DECIMAL(12,2) NOT NULL,
    CONSTRAINT `fk_detalle_nota_debito_nota` FOREIGN KEY (`id_nota_debito`) REFERENCES `nota_debito`(`id_nota_debito`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

SET FOREIGN_KEY_CHECKS = 1;
