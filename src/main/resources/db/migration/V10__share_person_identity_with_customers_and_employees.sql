-- La identidad vive en Persona; clientes y trabajadores representan roles.
-- Primero amplía Persona para poder trasladar todos los datos personales existentes.
SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='persona' AND column_name='fecha_nacimiento')=0,
    'ALTER TABLE `persona` ADD COLUMN `fecha_nacimiento` DATETIME(6) NULL', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='persona' AND column_name='genero')=0,
    'ALTER TABLE `persona` ADD COLUMN `genero` VARCHAR(1) NULL', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

-- El correo puede compartirse entre personas (por ejemplo, un correo familiar).
SET @index_name = (
    SELECT index_name FROM information_schema.statistics
    WHERE table_schema=DATABASE() AND table_name='persona' AND column_name='email' AND non_unique=0
    ORDER BY index_name LIMIT 1);
SET @ddl = IF(@index_name IS NULL, 'SELECT 1', CONCAT('ALTER TABLE `persona` DROP INDEX `', REPLACE(@index_name, '`', '``'), '`'));
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

SET @index_name = (
    SELECT index_name FROM information_schema.statistics
    WHERE table_schema=DATABASE() AND table_name='clientes' AND column_name='email' AND non_unique=0
    ORDER BY index_name LIMIT 1);
SET @ddl = IF(@index_name IS NULL, 'SELECT 1', CONCAT('ALTER TABLE `clientes` DROP INDEX `', REPLACE(@index_name, '`', '``'), '`'));
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='clientes' AND column_name='id_persona')=0,
    'ALTER TABLE `clientes` ADD COLUMN `id_persona` INT NULL', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

-- Si Persona ya existe para el documento, la conserva; en caso contrario, crea el registro central.
UPDATE `persona` p
JOIN `clientes` c ON TRIM(p.`documentos`) = TRIM(c.`numero_documento`)
SET p.`idtipo_documento` = c.`id_tipo_documento`,
    p.`nombre` = TRIM(c.`nombres`),
    p.`apellido` = TRIM(c.`apellidos`),
    p.`documentos` = TRIM(c.`numero_documento`),
    p.`telefono` = COALESCE(NULLIF(TRIM(c.`telefono`), ''), p.`telefono`),
    p.`email` = COALESCE(NULLIF(TRIM(c.`email`), ''), p.`email`),
    p.`fecha_nacimiento` = COALESCE(c.`fecha_nacimiento`, p.`fecha_nacimiento`),
    p.`genero` = COALESCE(c.`genero`, p.`genero`),
    p.`estado` = COALESCE(c.`activo`, p.`estado`, TRUE);

INSERT INTO `persona` (`idtipo_documento`, `nombre`, `apellido`, `documentos`, `telefono`, `email`, `fecha_nacimiento`, `genero`, `estado`)
SELECT c.`id_tipo_documento`, TRIM(c.`nombres`), TRIM(c.`apellidos`), TRIM(c.`numero_documento`),
       NULLIF(TRIM(c.`telefono`), ''), NULLIF(TRIM(c.`email`), ''), c.`fecha_nacimiento`, c.`genero`, COALESCE(c.`activo`, TRUE)
FROM `clientes` c
LEFT JOIN `persona` p ON TRIM(p.`documentos`) = TRIM(c.`numero_documento`)
WHERE p.`id_persona` IS NULL;

UPDATE `clientes` c
JOIN `persona` p ON TRIM(p.`documentos`) = TRIM(c.`numero_documento`)
SET c.`id_persona` = p.`id_persona`;

ALTER TABLE `clientes` MODIFY COLUMN `id_persona` INT NOT NULL;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.statistics WHERE table_schema=DATABASE() AND table_name='clientes' AND index_name='uk_clientes_persona')=0,
    'ALTER TABLE `clientes` ADD CONSTRAINT `uk_clientes_persona` UNIQUE (`id_persona`)', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.key_column_usage WHERE table_schema=DATABASE() AND table_name='clientes' AND column_name='id_persona' AND referenced_table_name='persona')=0,
    'ALTER TABLE `clientes` ADD CONSTRAINT `fk_clientes_persona` FOREIGN KEY (`id_persona`) REFERENCES `persona` (`id_persona`)', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

-- Quita la relación antigua al tipo de documento; ese dato ahora pertenece a Persona.
SET @constraint_name = (
    SELECT constraint_name FROM information_schema.key_column_usage
    WHERE table_schema=DATABASE() AND table_name='clientes' AND column_name='id_tipo_documento'
      AND referenced_table_name IS NOT NULL LIMIT 1);
SET @ddl = IF(@constraint_name IS NULL, 'SELECT 1', CONCAT('ALTER TABLE `clientes` DROP FOREIGN KEY `', REPLACE(@constraint_name, '`', '``'), '`'));
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

-- Elimina las copias de identidad de Cliente; conserva dirección y datos propios del rol cliente.
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='clientes' AND column_name='nombres')>0, 'ALTER TABLE `clientes` DROP COLUMN `nombres`', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='clientes' AND column_name='apellidos')>0, 'ALTER TABLE `clientes` DROP COLUMN `apellidos`', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='clientes' AND column_name='id_tipo_documento')>0, 'ALTER TABLE `clientes` DROP COLUMN `id_tipo_documento`', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='clientes' AND column_name='numero_documento')>0, 'ALTER TABLE `clientes` DROP COLUMN `numero_documento`', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='clientes' AND column_name='email')>0, 'ALTER TABLE `clientes` DROP COLUMN `email`', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='clientes' AND column_name='telefono')>0, 'ALTER TABLE `clientes` DROP COLUMN `telefono`', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='clientes' AND column_name='fecha_nacimiento')>0, 'ALTER TABLE `clientes` DROP COLUMN `fecha_nacimiento`', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
SET @ddl = IF((SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='clientes' AND column_name='genero')>0, 'ALTER TABLE `clientes` DROP COLUMN `genero`', 'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

CREATE TABLE IF NOT EXISTS `trabajadores` (
    `id_trabajador` INT AUTO_INCREMENT PRIMARY KEY,
    `id_persona` INT NOT NULL UNIQUE,
    `cargo` VARCHAR(100) NOT NULL,
    `area` VARCHAR(100),
    `sueldo` DECIMAL(12,2) NOT NULL DEFAULT 0,
    `fecha_contratacion` DATE NOT NULL,
    `activo` BOOLEAN NOT NULL DEFAULT TRUE,
    `fecha_creacion` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    `fecha_actualizacion` DATETIME(6) NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP(6),
    CONSTRAINT `fk_trabajadores_persona` FOREIGN KEY (`id_persona`) REFERENCES `persona` (`id_persona`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
