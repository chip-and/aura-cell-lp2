ALTER TABLE `usuarios`
    ADD COLUMN `whatsapp_telefono` VARCHAR(20) DEFAULT NULL,
    ADD COLUMN `whatsapp_notificaciones_habilitadas` TINYINT(1) NOT NULL DEFAULT 0,
    ADD COLUMN `whatsapp_consentimiento_fecha` DATETIME DEFAULT NULL,
    ADD COLUMN `whatsapp_desactivado_fecha` DATETIME DEFAULT NULL;
