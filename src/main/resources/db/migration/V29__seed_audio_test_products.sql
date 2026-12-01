INSERT INTO `marcas` (`nombre`, `pais_origen`, `activo`)
VALUES ('GENÉRICO', 'VARIOS', TRUE)
ON DUPLICATE KEY UPDATE `activo` = TRUE;

SET @marca_generica = (SELECT `id_marca` FROM `marcas` WHERE `nombre` = 'GENÉRICO' LIMIT 1);
SET @categoria_accesorios = (SELECT `id_categoria` FROM `categorias` WHERE `nombre` = 'ACCESORIOS' LIMIT 1);

INSERT INTO `producto`
    (`nombre`, `idmarca`, `idcategoria`, `codigo`, `cantidad_total`, `stock_minimo`, `ultimo_precio_compra`, `precio_venta`, `activo`)
SELECT 'Audífonos con cable [PRUEBA]', @marca_generica, @categoria_accesorios,
       'PRUEBA-AUD-002', 20, 2, 1.00, 2.00, TRUE
WHERE @marca_generica IS NOT NULL AND @categoria_accesorios IS NOT NULL
ON DUPLICATE KEY UPDATE `activo` = TRUE;

INSERT INTO `producto`
    (`nombre`, `idmarca`, `idcategoria`, `codigo`, `cantidad_total`, `stock_minimo`, `ultimo_precio_compra`, `precio_venta`, `activo`)
SELECT 'Audífonos básicos [PRUEBA]', @marca_generica, @categoria_accesorios,
       'PRUEBA-AUD-010', 20, 2, 5.00, 10.00, TRUE
WHERE @marca_generica IS NOT NULL AND @categoria_accesorios IS NOT NULL
ON DUPLICATE KEY UPDATE `activo` = TRUE;

INSERT INTO `producto`
    (`nombre`, `idmarca`, `idcategoria`, `codigo`, `cantidad_total`, `stock_minimo`, `ultimo_precio_compra`, `precio_venta`, `activo`)
SELECT 'Audífonos Bluetooth [PRUEBA]', @marca_generica, @categoria_accesorios,
       'PRUEBA-AUD-020', 10, 2, 12.00, 20.00, TRUE
WHERE @marca_generica IS NOT NULL AND @categoria_accesorios IS NOT NULL
ON DUPLICATE KEY UPDATE `activo` = TRUE;
