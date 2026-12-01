ALTER TABLE `usuarios`
    ADD COLUMN `nombre_completo` VARCHAR(120) NULL,
    ADD COLUMN `foto_perfil` VARCHAR(500) NULL;

-- El perfil público usa el avatar genérico.

CREATE TABLE `preferencias_usuario` (
    `id_usuario` INT NOT NULL PRIMARY KEY,
    `notificaciones_habilitadas` BOOLEAN NOT NULL DEFAULT TRUE,
    `notificar_ventas` BOOLEAN NOT NULL DEFAULT TRUE,
    `notificar_stock_bajo` BOOLEAN NOT NULL DEFAULT TRUE,
    `sonido_notificaciones` BOOLEAN NOT NULL DEFAULT FALSE,
    `tema` VARCHAR(12) NOT NULL DEFAULT 'system',
    `fecha_actualizacion` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    CONSTRAINT `fk_preferencias_usuario_usuario`
        FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `preferencias_usuario` (`id_usuario`)
SELECT `id_usuario` FROM `usuarios` WHERE `username` = 'admin'
ON DUPLICATE KEY UPDATE `id_usuario` = VALUES(`id_usuario`);

CREATE TABLE `notificaciones` (
    `id_notificacion` INT AUTO_INCREMENT PRIMARY KEY,
    `id_usuario` INT NOT NULL,
    `titulo` VARCHAR(120) NOT NULL,
    `mensaje` VARCHAR(500) NOT NULL,
    `tipo` VARCHAR(30) NOT NULL,
    `url` VARCHAR(300),
    `leida` BOOLEAN NOT NULL DEFAULT FALSE,
    `fecha_creacion` DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    INDEX `idx_notificaciones_usuario_fecha` (`id_usuario`, `fecha_creacion`),
    INDEX `idx_notificaciones_usuario_leida` (`id_usuario`, `leida`),
    CONSTRAINT `fk_notificaciones_usuario_usuario`
        FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
