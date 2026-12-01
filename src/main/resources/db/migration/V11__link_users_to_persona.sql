-- Una cuenta de acceso pertenece a una Persona; puede existir sin cliente.
-- Las cuentas históricas permanecen sin vínculo porque no tienen documento personal confiable.
SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.columns
     WHERE table_schema=DATABASE() AND table_name='usuarios' AND column_name='id_persona')=0,
    'ALTER TABLE `usuarios` ADD COLUMN `id_persona` INT NULL',
    'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.statistics
     WHERE table_schema=DATABASE() AND table_name='usuarios' AND index_name='uk_usuarios_persona')=0,
    'ALTER TABLE `usuarios` ADD CONSTRAINT `uk_usuarios_persona` UNIQUE (`id_persona`)',
    'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;

SET @ddl = IF(
    (SELECT COUNT(*) FROM information_schema.key_column_usage
     WHERE table_schema=DATABASE() AND table_name='usuarios' AND column_name='id_persona'
       AND referenced_table_name='persona')=0,
    'ALTER TABLE `usuarios` ADD CONSTRAINT `fk_usuarios_persona` FOREIGN KEY (`id_persona`) REFERENCES `persona` (`id_persona`)',
    'SELECT 1');
PREPARE migration_stmt FROM @ddl; EXECUTE migration_stmt; DEALLOCATE PREPARE migration_stmt;
