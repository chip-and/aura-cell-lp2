-- V1__init_schema.sql
-- Script de inicialización completa del esquema de base de datos
-- Sistema Integrado de Ventas - Versión 1.0

SET FOREIGN_KEY_CHECKS = 0;

-- ============================================================
-- TABLAS DE CATÁLOGO (Tipos y Maestros)
-- ============================================================

-- Tipos de documento
CREATE TABLE IF NOT EXISTS `tipode_documento` (
    `idtipo_documento` INT AUTO_INCREMENT PRIMARY KEY,
    `documento` VARCHAR(50) NOT NULL UNIQUE,
    `estado` BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `tipode_documento` (`documento`, `estado`) VALUES 
('DNI', TRUE),
('RUC', TRUE),
('PASAPORTE', TRUE),
('CARNET_EXTRANJERIA', TRUE)
ON DUPLICATE KEY UPDATE `estado` = VALUES(`estado`);

-- Tipos de entrega
CREATE TABLE IF NOT EXISTS `tipo_entrega` (
    `idtipo_entrega` INT AUTO_INCREMENT PRIMARY KEY,
    `nombre` VARCHAR(50) NOT NULL UNIQUE,
    `estado` BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `tipo_entrega` (`nombre`, `estado`) VALUES 
('DELIVERY', TRUE),
('RECOJO_TIENDA', TRUE),
('ENVIO_NACIONAL', TRUE)
ON DUPLICATE KEY UPDATE `estado` = VALUES(`estado`);

-- Tipos de dirección
CREATE TABLE IF NOT EXISTS `tipo_de_direccion` (
    `id_tipo_direccion` INT AUTO_INCREMENT PRIMARY KEY,
    `nombre` VARCHAR(50) NOT NULL UNIQUE,
    `estado` BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `tipo_de_direccion` (`nombre`, `estado`) VALUES 
('DOMICILIO', TRUE),
('TRABAJO', TRUE),
('OTRO', TRUE)
ON DUPLICATE KEY UPDATE `estado` = VALUES(`estado`);

-- Marcas
CREATE TABLE IF NOT EXISTS `marcas` (
    `id_marca` INT AUTO_INCREMENT PRIMARY KEY,
    `nombre` VARCHAR(100) NOT NULL UNIQUE,
    `pais_origen` VARCHAR(50),
    `activo` BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `marcas` (`nombre`, `pais_origen`, `activo`) VALUES
('SAMSUNG', 'COREA', TRUE),
('APPLE', 'USA', TRUE),
('XIAOMI', 'CHINA', TRUE),
('MOTOROLA', 'USA', TRUE),
('HUAWEI', 'CHINA', TRUE),
('NOKIA', 'FINLANDIA', TRUE),
('SONY', 'JAPON', TRUE),
('LG', 'COREA', TRUE)
ON DUPLICATE KEY UPDATE `activo` = VALUES(`activo`);

-- Categorías
CREATE TABLE IF NOT EXISTS `categorias` (
    `id_categoria` INT AUTO_INCREMENT PRIMARY KEY,
    `nombre` VARCHAR(100) NOT NULL UNIQUE,
    `descripcion` VARCHAR(255),
    `activo` BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `categorias` (`nombre`, `descripcion`, `activo`) VALUES
('SMARTPHONES', 'Teléfonos inteligentes', TRUE),
('TABLETS', 'Tabletas', TRUE),
('ACCESORIOS', 'Cargadores, fundas, audífonos', TRUE),
('WEARABLES', 'Relojes inteligentes, bandas', TRUE),
    ('Protección', 'Fundas y protectores de demostración', TRUE)
ON DUPLICATE KEY UPDATE `activo` = VALUES(`activo`);

-- Presentaciones
CREATE TABLE IF NOT EXISTS `presentaciones` (
    `id_presentacion` INT AUTO_INCREMENT PRIMARY KEY,
    `nombre` VARCHAR(50) NOT NULL UNIQUE,
    `descripcion` VARCHAR(200),
    `estado` BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `presentaciones` (`nombre`, `descripcion`, `estado`) VALUES 
('CAJA', 'Presentación en caja sellada', TRUE),
('BLISTER', 'Presentación en blíster', TRUE),
('BULK', 'Presentación a granel', TRUE),
('ESTUCHE', 'Presentación en estuche premium', TRUE)
ON DUPLICATE KEY UPDATE `estado` = VALUES(`estado`);

-- Unidades de medida
CREATE TABLE IF NOT EXISTS `unidades_medida` (
    `id_unidad_medida` INT AUTO_INCREMENT PRIMARY KEY,
    `nombre` VARCHAR(50) NOT NULL UNIQUE,
    `simbolo` VARCHAR(10) NOT NULL UNIQUE,
    `estado` BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `unidades_medida` (`nombre`, `simbolo`, `estado`) VALUES 
('UNIDAD', 'UND', TRUE),
('KILOGRAMO', 'KG', TRUE),
('GRAMO', 'G', TRUE),
('METRO', 'M', TRUE),
('CENTIMETRO', 'CM', TRUE),
('LITRO', 'L', TRUE),
('MILILITRO', 'ML', TRUE)
ON DUPLICATE KEY UPDATE `estado` = VALUES(`estado`);

-- ============================================================
-- TABLAS DE PERSONAS Y USUARIOS
-- ============================================================

-- Personas (base para clientes, usuarios, proveedores)
CREATE TABLE IF NOT EXISTS `persona` (
    `id_persona` INT AUTO_INCREMENT PRIMARY KEY,
    `idtipo_documento` INT NOT NULL,
    `nombre` VARCHAR(100) NOT NULL,
    `apellido` VARCHAR(100) NOT NULL,
    `documentos` VARCHAR(20) NOT NULL UNIQUE,
    `telefono` VARCHAR(20),
    `email` VARCHAR(150) UNIQUE,
    `id_tipopersona` INT,
    `estado` BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (`idtipo_documento`) REFERENCES `tipode_documento`(`idtipo_documento`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Usuarios del sistema
CREATE TABLE IF NOT EXISTS `usuarios` (
    `id_usuario` INT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL,
    `email` VARCHAR(100) NOT NULL UNIQUE,
    `rol` ENUM('ADMIN','VENDEDOR','ALMACEN') NOT NULL DEFAULT 'VENDEDOR',
    `activo` BOOLEAN DEFAULT TRUE,
    `fecha_creacion` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insertar usuario admin por defecto (password: admin123 -> BCrypt)
-- El administrador se inicializa desde las variables de entorno.

-- Roles y Permisos (sistema RBAC)
CREATE TABLE IF NOT EXISTS `roles` (
    `id_rol` INT AUTO_INCREMENT PRIMARY KEY,
    `nombre` VARCHAR(50) NOT NULL UNIQUE,
    `descripcion` VARCHAR(200),
    `estado` BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `roles` (`nombre`, `descripcion`, `estado`) VALUES 
('ADMIN', 'Administrador total del sistema', TRUE),
('VENDEDOR', 'Gestión de ventas y clientes', TRUE),
('ALMACEN', 'Gestión de inventario y stock', TRUE)
ON DUPLICATE KEY UPDATE `estado` = VALUES(`estado`);

CREATE TABLE IF NOT EXISTS `permisos` (
    `id_permiso` INT AUTO_INCREMENT PRIMARY KEY,
    `nombre` VARCHAR(100) NOT NULL UNIQUE,
    `descripcion` VARCHAR(200),
    `recurso` VARCHAR(50) NOT NULL,
    `accion` VARCHAR(20) NOT NULL,
    `estado` BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `permisos` (`nombre`, `descripcion`, `recurso`, `accion`, `estado`) VALUES 
('VER_PRODUCTOS', 'Ver lista de productos', 'productos', 'READ', TRUE),
('CREAR_PRODUCTOS', 'Crear nuevos productos', 'productos', 'CREATE', TRUE),
('EDITAR_PRODUCTOS', 'Editar productos existentes', 'productos', 'UPDATE', TRUE),
('ELIMINAR_PRODUCTOS', 'Eliminar productos', 'productos', 'DELETE', TRUE),
('VER_CLIENTES', 'Ver lista de clientes', 'clientes', 'READ', TRUE),
('CREAR_CLIENTES', 'Crear nuevos clientes', 'clientes', 'CREATE', TRUE),
('EDITAR_CLIENTES', 'Editar clientes existentes', 'clientes', 'UPDATE', TRUE),
('VER_VENTAS', 'Ver ventas y reportes', 'ventas', 'READ', TRUE),
('CREAR_VENTAS', 'Registrar nuevas ventas', 'ventas', 'CREATE', TRUE),
('ANULAR_VENTAS', 'Anular ventas realizadas', 'ventas', 'DELETE', TRUE),
('VER_COMPRAS', 'Ver pedidos y compras', 'pedidos', 'READ', TRUE),
('CREAR_COMPRAS', 'Crear pedidos a proveedores', 'pedidos', 'CREATE', TRUE),
('VER_INVENTARIO', 'Ver movimientos de inventario', 'inventario', 'READ', TRUE),
('REGISTRAR_MOVIMIENTOS', 'Registrar entradas/salidas', 'inventario', 'CREATE', TRUE),
('VER_REPORTES', 'Ver reportes y dashboards', 'reportes', 'READ', TRUE),
('EXPORTAR_REPORTES', 'Exportar reportes a Excel', 'reportes', 'EXPORT', TRUE),
('GESTIONAR_USUARIOS', 'Crear/editar/eliminar usuarios', 'usuarios', 'MANAGE', TRUE),
('GESTIONAR_ROLES', 'Gestionar roles y permisos', 'roles', 'MANAGE', TRUE),
('GESTIONAR_CONFIG', 'Gestionar configuración del sistema', 'configuracion', 'MANAGE', TRUE)
ON DUPLICATE KEY UPDATE `estado` = VALUES(`estado`);

CREATE TABLE IF NOT EXISTS `rol_permisos` (
    `id_rol` INT NOT NULL,
    `id_permiso` INT NOT NULL,
    PRIMARY KEY (`id_rol`, `id_permiso`),
    FOREIGN KEY (`id_rol`) REFERENCES `roles`(`id_rol`) ON DELETE CASCADE,
    FOREIGN KEY (`id_permiso`) REFERENCES `permisos`(`id_permiso`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Asignar permisos a roles por defecto
INSERT INTO `rol_permisos` (`id_rol`, `id_permiso`) 
SELECT r.`id_rol`, p.`id_permiso` FROM `roles` r CROSS JOIN `permisos` p WHERE r.`nombre` = 'ADMIN'
ON DUPLICATE KEY UPDATE `id_rol` = VALUES(`id_rol`);

INSERT INTO `rol_permisos` (`id_rol`, `id_permiso`) 
SELECT r.`id_rol`, p.`id_permiso` FROM `roles` r JOIN `permisos` p ON p.`recurso` IN ('productos','clientes','ventas','pedidos','inventario') WHERE r.`nombre` = 'VENDEDOR'
ON DUPLICATE KEY UPDATE `id_rol` = VALUES(`id_rol`);

INSERT INTO `rol_permisos` (`id_rol`, `id_permiso`) 
SELECT r.`id_rol`, p.`id_permiso` FROM `roles` r JOIN `permisos` p ON p.`recurso` IN ('productos','inventario') WHERE r.`nombre` = 'ALMACEN'
ON DUPLICATE KEY UPDATE `id_rol` = VALUES(`id_rol`);

-- ============================================================
-- TABLAS DE CLIENTES Y DIRECCIONES
-- ============================================================

-- Clientes
CREATE TABLE IF NOT EXISTS `clientes` (
    `id_cliente` INT AUTO_INCREMENT PRIMARY KEY,
    `nombres` VARCHAR(100) NOT NULL,
    `apellidos` VARCHAR(100) NOT NULL,
    `id_tipo_documento` INT NOT NULL,
    `numero_documento` VARCHAR(20) NOT NULL UNIQUE,
    `email` VARCHAR(150) NOT NULL UNIQUE,
    `telefono` VARCHAR(20),
    `direccion` VARCHAR(255),
    `distrito` VARCHAR(100),
    `provincia` VARCHAR(100),
    `departamento` VARCHAR(100),
    `fecha_nacimiento` DATETIME(6),
    `genero` CHAR(1),
    `activo` BOOLEAN DEFAULT TRUE,
    `fecha_registro` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `fecha_actualizacion` DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    FOREIGN KEY (`id_tipo_documento`) REFERENCES `tipode_documento`(`idtipo_documento`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Direcciones
CREATE TABLE IF NOT EXISTS `direcciones` (
    `id_direccion` INT AUTO_INCREMENT PRIMARY KEY,
    `direccion` VARCHAR(255) NOT NULL,
    `id_distrito` INT,
    `distrito` VARCHAR(100),
    `provincia` VARCHAR(100),
    `departamento` VARCHAR(100),
    `id_tipo_direccion` INT NOT NULL,
    `id_cliente` INT NOT NULL,
    `estado` BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (`id_tipo_direccion`) REFERENCES `tipo_de_direccion`(`id_tipo_direccion`),
    FOREIGN KEY (`id_cliente`) REFERENCES `clientes`(`id_cliente`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Proveedores
CREATE TABLE IF NOT EXISTS `proveedores` (
    `id_proveedor` INT AUTO_INCREMENT PRIMARY KEY,
    `empresa` VARCHAR(150) NOT NULL,
    `contacto` VARCHAR(120),
    `tipo_documento` VARCHAR(30) DEFAULT 'RUC',
    `documento` VARCHAR(20) NOT NULL UNIQUE,
    `categoria` VARCHAR(100),
    `telefono` VARCHAR(20),
    `email` VARCHAR(150),
    `direccion` VARCHAR(255),
    `distrito` VARCHAR(100),
    `provincia` VARCHAR(100),
    `departamento` VARCHAR(100),
    `activo` BOOLEAN NOT NULL DEFAULT TRUE,
    `fecha_creacion` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- TABLAS DE PRODUCTOS E INVENTARIO
-- ============================================================

-- Productos
CREATE TABLE IF NOT EXISTS `producto` (
    `idproducto` INT AUTO_INCREMENT PRIMARY KEY,
    `nombre` VARCHAR(150) NOT NULL,
    `idmarca` INT NOT NULL,
    `idcategoria` INT NOT NULL,
    `idpresentacion` INT,
    `idunidad_medida` INT,
    `codigo` VARCHAR(50) NOT NULL UNIQUE,
    `cantidad_total` DOUBLE NOT NULL DEFAULT 0,
    `stock_minimo` DOUBLE NOT NULL DEFAULT 0,
    `ultimo_precio_compra` DOUBLE,
    `precio_venta` DOUBLE NOT NULL DEFAULT 0,
    `activo` BOOLEAN DEFAULT TRUE,
    FOREIGN KEY (`idmarca`) REFERENCES `marcas`(`id_marca`),
    FOREIGN KEY (`idcategoria`) REFERENCES `categorias`(`id_categoria`),
    FOREIGN KEY (`idpresentacion`) REFERENCES `presentaciones`(`id_presentacion`),
    FOREIGN KEY (`idunidad_medida`) REFERENCES `unidades_medida`(`id_unidad_medida`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Celulares (especialización de productos)
CREATE TABLE IF NOT EXISTS `celulares` (
    `id_celular` INT AUTO_INCREMENT PRIMARY KEY,
    `modelo` VARCHAR(150) NOT NULL,
    `id_marca` INT NOT NULL,
    `id_categoria` INT NOT NULL,
    `codigo` VARCHAR(50) NOT NULL UNIQUE,
    `precio_compra` DECIMAL(10,2),
    `precio_venta` DECIMAL(10,2) NOT NULL,
    `stock` INT NOT NULL DEFAULT 0,
    `stock_minimo` INT DEFAULT 5,
    `descripcion` TEXT,
    `pantalla_pulgadas` DECIMAL(3,1),
    `resolucion` VARCHAR(50),
    `procesador` VARCHAR(100),
    `ram_gb` INT NOT NULL,
    `almacenamiento_gb` INT NOT NULL,
    `camara_trasera_mp` DECIMAL(4,1),
    `camara_frontal_mp` DECIMAL(4,1),
    `bateria_mah` INT,
    `sistema_operativo` VARCHAR(50),
    `color` VARCHAR(30),
    `peso_gramos` INT,
    `conectividad` VARCHAR(200),
    `imagen_principal` VARCHAR(500),
    `imagenes_adicionales` TEXT,
    `activo` BOOLEAN DEFAULT TRUE,
    `destacado` BOOLEAN DEFAULT FALSE,
    `fecha_creacion` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `fecha_actualizacion` DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    FOREIGN KEY (`id_marca`) REFERENCES `marcas`(`id_marca`),
    FOREIGN KEY (`id_categoria`) REFERENCES `categorias`(`id_categoria`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Vistas de productos
CREATE OR REPLACE VIEW `vista_productos` AS
SELECT 
    p.`idproducto`,
    p.`codigo`,
    p.`nombre`,
    um.`simbolo` AS `unidad_medida`,
    m.`nombre` AS `nombremarca`,
    c.`nombre` AS `nombrecategoria`,
    pr.`nombre` AS `nombrepresentacion`,
    p.`cantidad_total`,
    p.`stock_minimo`,
    p.`ultimo_precio_compra`,
    p.`precio_venta`
FROM `producto` p
LEFT JOIN `marcas` m ON p.`idmarca` = m.`id_marca`
LEFT JOIN `categorias` c ON p.`idcategoria` = c.`id_categoria`
LEFT JOIN `presentaciones` pr ON p.`idpresentacion` = pr.`id_presentacion`
LEFT JOIN `unidades_medida` um ON p.`idunidad_medida` = um.`id_unidad_medida`
WHERE p.`activo` = TRUE;

CREATE OR REPLACE VIEW `vw_productos_venta` AS
SELECT 
    p.`idproducto`,
    p.`codigo`,
    p.`nombre`,
    um.`simbolo` AS `unidad_medida`,
    m.`nombre` AS `nombremarca`,
    c.`nombre` AS `nombrecategoria`,
    pr.`nombre` AS `nombrepresentacion`,
    p.`cantidad_total` AS `cantidad_total`,
    p.`precio_venta` AS `precio_venta`
FROM `producto` p
LEFT JOIN `marcas` m ON p.`idmarca` = m.`id_marca`
LEFT JOIN `categorias` c ON p.`idcategoria` = c.`id_categoria`
LEFT JOIN `presentaciones` pr ON p.`idpresentacion` = pr.`id_presentacion`
LEFT JOIN `unidades_medida` um ON p.`idunidad_medida` = um.`id_unidad_medida`
WHERE p.`activo` = TRUE;

-- ============================================================
-- TABLAS DE VENTAS Y COMPROBANTES
-- ============================================================

-- Comprobantes
CREATE TABLE IF NOT EXISTS `comprobante` (
    `idcomprobante` INT AUTO_INCREMENT PRIMARY KEY,
    `idserie` INT NOT NULL,
    `numero` VARCHAR(8) NOT NULL,
    `fecha` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `moneda` VARCHAR(10),
    `idtipo_comprobantes` INT NOT NULL,
    `igv` DOUBLE DEFAULT 0,
    `importe` DOUBLE DEFAULT 0,
    `idcliente` INT NOT NULL,
    `estado` BOOLEAN DEFAULT TRUE,
    CONSTRAINT `uk_comprobante_serie_numero` UNIQUE (`idserie`, `numero`),
    FOREIGN KEY (`idcliente`) REFERENCES `clientes`(`id_cliente`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Notas de débito y sus conceptos
CREATE TABLE IF NOT EXISTS `nota_debito` (
    `id_nota_debito` INT AUTO_INCREMENT PRIMARY KEY,
    `serie` VARCHAR(4) NOT NULL,
    `numero` VARCHAR(8) NOT NULL,
    `id_comprobante_origen` INT NOT NULL,
    `motivo` VARCHAR(250) NOT NULL,
    `moneda` VARCHAR(10) NOT NULL,
    `subtotal` DECIMAL(12,2) NOT NULL,
    `igv` DECIMAL(12,2) NOT NULL,
    `importe_total` DECIMAL(12,2) NOT NULL,
    `fecha_emision` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `estado` BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT `uk_nota_debito_serie_numero` UNIQUE (`serie`, `numero`),
    CONSTRAINT `fk_nota_debito_comprobante_origen` FOREIGN KEY (`id_comprobante_origen`) REFERENCES `comprobante`(`idcomprobante`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `detalle_nota_debito` (
    `id_detalle_nota_debito` INT AUTO_INCREMENT PRIMARY KEY,
    `id_nota_debito` INT NOT NULL,
    `descripcion` VARCHAR(250) NOT NULL,
    `cantidad` INT NOT NULL,
    `precio_unitario` DECIMAL(12,2) NOT NULL,
    `subtotal` DECIMAL(12,2) NOT NULL,
    CONSTRAINT `fk_detalle_nota_debito_nota` FOREIGN KEY (`id_nota_debito`) REFERENCES `nota_debito`(`id_nota_debito`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Ventas
CREATE TABLE IF NOT EXISTS `venta` (
    `idventa` INT AUTO_INCREMENT PRIMARY KEY,
    `idcomprobante` INT NOT NULL,
    `idcliente` INT NOT NULL,
    `idserie` INT NOT NULL,
    `idtipo_comprobantes` INT NOT NULL,
    `moneda` VARCHAR(10),
    `total` DOUBLE,
    `igv` DOUBLE,
    `estado` BOOLEAN,
    `fecha` DATETIME(6),
    FOREIGN KEY (`idcomprobante`) REFERENCES `comprobante`(`idcomprobante`),
    FOREIGN KEY (`idcliente`) REFERENCES `clientes`(`id_cliente`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Detalle de ventas
CREATE TABLE IF NOT EXISTS `detalle_ventas` (
    `iddetalle` INT AUTO_INCREMENT PRIMARY KEY,
    `idcomprobante` INT NOT NULL,
    `idproducto` INT NOT NULL,
    `cantidad` INT NOT NULL,
    `precio_unitario` DOUBLE NOT NULL,
    `subtotal` DOUBLE,
    FOREIGN KEY (`idcomprobante`) REFERENCES `comprobante`(`idcomprobante`) ON DELETE CASCADE,
    FOREIGN KEY (`idproducto`) REFERENCES `producto`(`idproducto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Compras a proveedores
CREATE TABLE IF NOT EXISTS `compras` (
    `id_compra` INT AUTO_INCREMENT PRIMARY KEY,
    `numero_compra` VARCHAR(40) NOT NULL UNIQUE,
    `id_proveedor` INT NOT NULL,
    `estado` ENUM('REGISTRADA','ANULADA') NOT NULL DEFAULT 'REGISTRADA',
    `subtotal` DECIMAL(12,2) NOT NULL DEFAULT 0,
    `igv` DECIMAL(12,2) NOT NULL DEFAULT 0,
    `total` DECIMAL(12,2) NOT NULL DEFAULT 0,
    `observaciones` VARCHAR(500),
    `fecha_compra` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    FOREIGN KEY (`id_proveedor`) REFERENCES `proveedores`(`id_proveedor`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `detalle_compras` (
    `id_detalle_compra` INT AUTO_INCREMENT PRIMARY KEY,
    `id_compra` INT NOT NULL,
    `id_producto` INT NOT NULL,
    `cantidad` INT NOT NULL,
    `precio_unitario` DECIMAL(12,2) NOT NULL,
    `subtotal` DECIMAL(12,2) NOT NULL,
    FOREIGN KEY (`id_compra`) REFERENCES `compras`(`id_compra`) ON DELETE CASCADE,
    FOREIGN KEY (`id_producto`) REFERENCES `producto`(`idproducto`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- TABLAS DE PEDIDOS (COMPRAS)
-- ============================================================

-- Pedidos
CREATE TABLE IF NOT EXISTS `pedidos` (
    `id_pedido` INT AUTO_INCREMENT PRIMARY KEY,
    `numero_pedido` VARCHAR(40) NOT NULL UNIQUE,
    `id_cliente` INT NOT NULL,
    `estado` ENUM('PENDIENTE','CONFIRMADO','PROCESANDO','ENVIADO','ENTREGADO','CANCELADO','DEVUELTO') NOT NULL DEFAULT 'PENDIENTE',
    `metodo_pago` ENUM('EFECTIVO','TARJETA_CREDITO','TARJETA_DEBITO','TRANSFERENCIA','YAPE','PLIN','OTRO'),
    `subtotal` DECIMAL(12,2) DEFAULT 0,
    `igv` DECIMAL(12,2) DEFAULT 0,
    `descuento` DECIMAL(12,2) DEFAULT 0,
    `total` DECIMAL(12,2) DEFAULT 0,
    `direccion_envio` TEXT,
    `referencia_envio` VARCHAR(200),
    `telefono_contacto` VARCHAR(20),
    `notas` TEXT,
    `fecha_pedido` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `fecha_confirmacion` DATETIME(6),
    `fecha_envio` DATETIME(6),
    `fecha_entrega` DATETIME(6),
    `fecha_actualizacion` DATETIME(6) DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    FOREIGN KEY (`id_cliente`) REFERENCES `clientes`(`id_cliente`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Detalle de pedidos
CREATE TABLE IF NOT EXISTS `detalle_pedidos` (
    `id_detalle` INT AUTO_INCREMENT PRIMARY KEY,
    `id_pedido` INT NOT NULL,
    `id_celular` INT NOT NULL,
    `cantidad` INT NOT NULL,
    `precio_unitario` DECIMAL(10,2) NOT NULL,
    `descuento` DECIMAL(10,2) DEFAULT 0,
    `subtotal` DECIMAL(10,2) NOT NULL,
    FOREIGN KEY (`id_pedido`) REFERENCES `pedidos`(`id_pedido`) ON DELETE CASCADE,
    FOREIGN KEY (`id_celular`) REFERENCES `celulares`(`id_celular`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- TABLAS DE INVENTARIO Y MOVIMIENTOS
-- ============================================================

CREATE TABLE IF NOT EXISTS `movimientos_inventario` (
    `id_movimiento` INT AUTO_INCREMENT PRIMARY KEY,
    `tipo_movimiento` ENUM('ENTRADA','SALIDA','TRANSFERENCIA','AJUSTE') NOT NULL,
    `origen` ENUM('COMPRA','VENTA','DEVOLUCION_CLIENTE','DEVOLUCION_PROVEEDOR','AJUSTE_INVENTARIO','TRANSFERENCIA','INICIAL') NOT NULL,
    `id_producto` INT NOT NULL,
    `id_celular` INT,
    `cantidad` INT NOT NULL,
    `precio_unitario` DECIMAL(10,2),
    `costo_total` DECIMAL(12,2),
    `documento_referencia_tipo` VARCHAR(20),
    `documento_referencia_id` INT,
    `observaciones` VARCHAR(500),
    `id_usuario` INT,
    `fecha_movimiento` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `stock_anterior` INT,
    `stock_posterior` INT,
    FOREIGN KEY (`id_producto`) REFERENCES `producto`(`idproducto`),
    FOREIGN KEY (`id_celular`) REFERENCES `celulares`(`id_celular`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- TABLAS DE CONFIGURACIÓN Y RBAC
-- ============================================================

-- Configuración del sistema
CREATE TABLE IF NOT EXISTS `configuracion` (
    `id_configuracion` INT AUTO_INCREMENT PRIMARY KEY,
    `clave` VARCHAR(100) NOT NULL UNIQUE,
    `valor` TEXT,
    `descripcion` VARCHAR(200),
    `tipo` ENUM('STRING','NUMBER','BOOLEAN','JSON') NOT NULL,
    `editable` BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `configuracion` (`clave`, `valor`, `descripcion`, `tipo`, `editable`) VALUES 
('SISTEMA_NOMBRE', 'Sistema Integrado de Ventas', 'Nombre del sistema', 'STRING', TRUE),
('SISTEMA_VERSION', '1.0.0', 'Versión del sistema', 'STRING', FALSE),
('MONEDA_DEFAULT', 'PEN', 'Moneda por defecto', 'STRING', TRUE),
('IGV_PORCENTAJE', '18', 'Porcentaje de IGV', 'NUMBER', TRUE),
('MONEDA_SIMBOLO', 'S/', 'Símbolo de moneda', 'STRING', TRUE),
('EMPRESA_NOMBRE', 'Aura-Cell Demo', 'Nombre de la empresa', 'STRING', TRUE),
('EMPRESA_RUC', '00000000000', 'RUC de la empresa', 'STRING', TRUE),
('EMPRESA_DIRECCION', 'Avenida Demostración 100', 'Dirección de la empresa', 'STRING', TRUE),
('EMPRESA_TELEFONO', '', 'Teléfono de contacto', 'STRING', TRUE),
('EMPRESA_EMAIL', 'contacto@example.invalid', 'Email de contacto', 'STRING', TRUE),
('STOCK_ALERTA_PORCENTAJE', '20', 'Porcentaje para alerta de stock bajo', 'NUMBER', TRUE),
('PAGINACION_DEFAULT', '10', 'Registros por página por defecto', 'NUMBER', TRUE),
('JWT_EXPIRACION_HORAS', '24', 'Horas de expiración del token JWT', 'NUMBER', TRUE)
ON DUPLICATE KEY UPDATE `valor` = VALUES(`valor`);

-- Series de comprobantes
CREATE TABLE IF NOT EXISTS `series` (
    `id_serie` INT AUTO_INCREMENT PRIMARY KEY,
    `serie` VARCHAR(4) NOT NULL UNIQUE,
    `tipo_comprobante` VARCHAR(20) NOT NULL,
    `numero_actual` INT DEFAULT 0,
    `activo` BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `series` (`serie`, `tipo_comprobante`, `numero_actual`, `activo`) VALUES 
('F001', 'FACTURA', 0, TRUE),
('B001', 'BOLETA', 0, TRUE),
('T001', 'TICKET', 0, TRUE)
ON DUPLICATE KEY UPDATE `activo` = VALUES(`activo`);

-- Tipos de comprobantes
CREATE TABLE IF NOT EXISTS `tipo_comprobantes` (
    `idtipo_comprobantes` INT AUTO_INCREMENT PRIMARY KEY,
    `nombre` VARCHAR(50) NOT NULL UNIQUE,
    `codigo_sunat` VARCHAR(2),
    `estado` BOOLEAN DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `tipo_comprobantes` (`nombre`, `codigo_sunat`, `estado`) VALUES 
('FACTURA', '01', TRUE),
('BOLETA', '03', TRUE),
('NOTA_CREDITO', '07', TRUE),
('NOTA_DEBITO', '08', TRUE),
('GUIA_REMISION', '09', TRUE)
ON DUPLICATE KEY UPDATE `estado` = VALUES(`estado`);

-- ============================================================
-- DATOS INICIALES DE PRUEBA
-- ============================================================

-- Productos de ejemplo
INSERT INTO `producto` (`nombre`, `idmarca`, `idcategoria`, `idpresentacion`, `idunidad_medida`, `codigo`, `cantidad_total`, `stock_minimo`, `ultimo_precio_compra`, `precio_venta`, `activo`) VALUES
('Galaxy S24 Ultra', 1, 1, 1, 1, 'SAM-S24U-256', 15, 5, 4500.00, 5999.00, TRUE),
('iPhone 15 Pro Max', 2, 1, 1, 1, 'APL-15PM-256', 10, 3, 5200.00, 6999.00, TRUE),
('Redmi Note 13 Pro', 3, 1, 1, 1, 'XIA-13P-256', 25, 10, 1200.00, 1899.00, TRUE),
('Moto Edge 40', 4, 1, 1, 1, 'MOT-E40-256', 8, 3, 1800.00, 2499.00, TRUE),
('Cargador Samsung 25W', 1, 3, 2, 1, 'SAM-CRG-25W', 50, 10, 45.00, 89.00, TRUE),
('Funda iPhone 15 Pro', 2, 3, 2, 1, 'APL-FUN-15P', 30, 5, 25.00, 59.00, TRUE),
('Auriculares Xiaomi', 3, 3, 2, 1, 'XIA-AUD-BT', 20, 5, 120.00, 199.00, TRUE)
ON DUPLICATE KEY UPDATE `activo` = VALUES(`activo`);

-- Celulares de ejemplo
INSERT INTO `celulares` (`modelo`, `id_marca`, `id_categoria`, `codigo`, `precio_compra`, `precio_venta`, `stock`, `stock_minimo`, `descripcion`, `pantalla_pulgadas`, `resolucion`, `procesador`, `ram_gb`, `almacenamiento_gb`, `camara_trasera_mp`, `camara_frontal_mp`, `bateria_mah`, `sistema_operativo`, `color`, `peso_gramos`, `conectividad`, `activo`) VALUES
('Galaxy S24 Ultra', 1, 1, 'SAM-S24U-256-BK', 4500.00, 5999.00, 10, 3, 'Samsung Galaxy S24 Ultra 256GB Negro', 6.8, '3088x1440', 'Snapdragon 8 Gen 3', 12, 256, 200, 12, 5000, 'Android 14', 'Negro', 232, '5G, WiFi 7, BT 5.3', TRUE),
('iPhone 15 Pro Max', 2, 1, 'APL-15PM-256-TI', 5200.00, 6999.00, 8, 2, 'iPhone 15 Pro Max 256GB Titanio', 6.7, '2796x1290', 'A17 Pro', 8, 256, 48, 12, 4441, 'iOS 17', 'Titanio Natural', 221, '5G, WiFi 6E, BT 5.3', TRUE),
('Redmi Note 13 Pro', 3, 1, 'XIA-13P-256-BL', 1200.00, 1899.00, 15, 5, 'Xiaomi Redmi Note 13 Pro 256GB Azul', 6.67, '2712x1220', 'Snapdragon 7s Gen 2', 8, 256, 200, 16, 5100, 'Android 13', 'Azul', 187, '5G, WiFi 6, BT 5.2', TRUE),
    ('Equipo de prueba 4', 1, 1, 'DEMO-MOVIL-4', 400.00, 590.00, 10, 2, 'Equipo ficticio para comprobaciones locales', 6.1, '1080x2400', 'Octa-core', 4, 128, 48, 12, 4500, 'Android', 'Negro', 180, 'Wi-Fi, 4G', TRUE),
    ('Equipo de prueba 5', 1, 1, 'DEMO-MOVIL-5', 400.00, 590.00, 10, 2, 'Equipo ficticio para comprobaciones locales', 6.1, '1080x2400', 'Octa-core', 4, 128, 48, 12, 4500, 'Android', 'Negro', 180, 'Wi-Fi, 4G', TRUE)
ON DUPLICATE KEY UPDATE `activo` = VALUES(`activo`);

-- Clientes de ejemplo
INSERT INTO `clientes` (`nombres`, `apellidos`, `id_tipo_documento`, `numero_documento`, `email`, `telefono`, `direccion`, `distrito`, `provincia`, `departamento`, `activo`) VALUES
    ('Cliente', 'Prueba 01', 1, '00000001', 'cliente01@example.invalid', NULL, 'Calle Demostración 101', 'Distrito Demo', 'Provincia Demo', 'Departamento Demo', TRUE),
    ('Cliente', 'Prueba 02', 1, '00000002', 'cliente02@example.invalid', NULL, 'Calle Demostración 102', 'Distrito Demo', 'Provincia Demo', 'Departamento Demo', TRUE),
    ('Cliente', 'Prueba 03', 1, '00000003', 'cliente03@example.invalid', NULL, 'Calle Demostración 103', 'Distrito Demo', 'Provincia Demo', 'Departamento Demo', TRUE),
    ('Cliente', 'Prueba 04', 1, '00000004', 'cliente04@example.invalid', NULL, 'Calle Demostración 104', 'Distrito Demo', 'Provincia Demo', 'Departamento Demo', TRUE),
    ('Cliente', 'Prueba 05', 1, '00000005', 'cliente05@example.invalid', NULL, 'Calle Demostración 105', 'Distrito Demo', 'Provincia Demo', 'Departamento Demo', TRUE);

-- Direcciones de ejemplo
INSERT INTO `direcciones` (`direccion`, `distrito`, `provincia`, `departamento`, `id_tipo_direccion`, `id_cliente`, `estado`) VALUES
    ('Calle Demostración 101', 'Distrito Demo', 'Provincia Demo', 'Departamento Demo', 1, 1, TRUE),
    ('Calle Demostración 102', 'Distrito Demo', 'Provincia Demo', 'Departamento Demo', 1, 2, TRUE),
    ('Calle Demostración 103', 'Distrito Demo', 'Provincia Demo', 'Departamento Demo', 1, 3, TRUE),
    ('Calle Demostración 104', 'Distrito Demo', 'Provincia Demo', 'Departamento Demo', 1, 4, TRUE),
    ('Calle Demostración 105', 'Distrito Demo', 'Provincia Demo', 'Departamento Demo', 1, 5, TRUE);

-- Pedido de ejemplo
INSERT INTO `pedidos` (`numero_pedido`, `id_cliente`, `estado`, `metodo_pago`, `subtotal`, `igv`, `descuento`, `total`, `direccion_envio`, `telefono_contacto`, `fecha_pedido`) VALUES
    ('DEMO-01', 1, 'PENDIENTE', 'EFECTIVO', 500.00, 90.00, 0.00, 590.00, 'Calle Demostración 101', NULL, '2026-11-01 10:00:00'),
    ('DEMO-02', 2, 'PENDIENTE', 'EFECTIVO', 500.00, 90.00, 0.00, 590.00, 'Calle Demostración 102', NULL, '2026-11-01 10:00:00'),
    ('DEMO-03', 3, 'PENDIENTE', 'EFECTIVO', 500.00, 90.00, 0.00, 590.00, 'Calle Demostración 103', NULL, '2026-11-01 10:00:00'),
    ('DEMO-04', 4, 'PENDIENTE', 'EFECTIVO', 500.00, 90.00, 0.00, 590.00, 'Calle Demostración 104', NULL, '2026-11-01 10:00:00'),
    ('DEMO-05', 5, 'PENDIENTE', 'EFECTIVO', 500.00, 90.00, 0.00, 590.00, 'Calle Demostración 105', NULL, '2026-11-01 10:00:00');

-- Detalle de pedido ejemplo
INSERT INTO `detalle_pedidos` (`id_pedido`, `id_celular`, `cantidad`, `precio_unitario`, `descuento`, `subtotal`) VALUES
    (1, 1, 1, 500.00, 0.00, 500.00),
    (2, 2, 1, 500.00, 0.00, 500.00),
    (3, 3, 1, 500.00, 0.00, 500.00),
    (4, 4, 1, 500.00, 0.00, 500.00),
    (5, 5, 1, 500.00, 0.00, 500.00);

-- ============================================================
-- ÍNDICES ADICIONALES PARA RENDIMIENTO
-- ============================================================

CREATE INDEX `idx_producto_codigo` ON `producto`(`codigo`);
CREATE INDEX `idx_producto_marca_categoria` ON `producto`(`idmarca`, `idcategoria`, `activo`);
CREATE INDEX `idx_celulares_codigo` ON `celulares`(`codigo`);
CREATE INDEX `idx_clientes_documento` ON `clientes`(`numero_documento`);
CREATE INDEX `idx_clientes_email` ON `clientes`(`email`);
CREATE INDEX `idx_comprobante_numero` ON `comprobante`(`numero`);
CREATE INDEX `idx_comprobante_fecha` ON `comprobante`(`fecha`);
CREATE INDEX `idx_venta_fecha` ON `venta`(`fecha`);
CREATE INDEX `idx_pedidos_fecha` ON `pedidos`(`fecha_pedido`);
CREATE INDEX `idx_pedidos_cliente` ON `pedidos`(`id_cliente`, `estado`);
CREATE INDEX `idx_movimientos_producto_fecha` ON `movimientos_inventario`(`id_producto`, `fecha_movimiento`);
CREATE INDEX `idx_movimientos_fecha` ON `movimientos_inventario`(`fecha_movimiento`);
CREATE INDEX `idx_configuracion_clave` ON `configuracion`(`clave`);
CREATE INDEX `idx_usuarios_username` ON `usuarios`(`username`);
CREATE INDEX `idx_usuarios_email` ON `usuarios`(`email`);

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- FIN DEL SCRIPT
-- ============================================================
