-- Keep the schema aligned with Cliente.genero (String, length 1).
ALTER TABLE `clientes`
    MODIFY COLUMN `genero` VARCHAR(1) NULL;
