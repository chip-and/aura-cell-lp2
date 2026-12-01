-- Registra las inicializaciones únicas ejecutadas por la aplicación al arrancar.
CREATE TABLE IF NOT EXISTS `app_bootstrap_state` (
    `initialization_key` VARCHAR(80) NOT NULL PRIMARY KEY,
    `completed_at` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
