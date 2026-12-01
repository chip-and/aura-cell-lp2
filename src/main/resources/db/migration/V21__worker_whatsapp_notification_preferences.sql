ALTER TABLE `trabajadores`
    ADD COLUMN `whatsapp_notificaciones_habilitadas` TINYINT(1) NOT NULL DEFAULT 0,
    ADD COLUMN `whatsapp_telefono_autorizado` VARCHAR(20) DEFAULT NULL,
    ADD COLUMN `whatsapp_consentimiento_fecha` DATETIME DEFAULT NULL,
    ADD COLUMN `whatsapp_consentimiento_por` INT DEFAULT NULL,
    ADD COLUMN `whatsapp_desactivado_fecha` DATETIME DEFAULT NULL,
    ADD CONSTRAINT `fk_trabajadores_whatsapp_consentimiento_usuario`
        FOREIGN KEY (`whatsapp_consentimiento_por`) REFERENCES `usuarios` (`id_usuario`) ON DELETE SET NULL;
