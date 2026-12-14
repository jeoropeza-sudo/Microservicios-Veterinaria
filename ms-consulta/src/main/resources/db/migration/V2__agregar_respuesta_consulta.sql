ALTER TABLE consultas
    ADD COLUMN respuesta TEXT NULL,
    ADD COLUMN fecha_respuesta DATETIME(6) NULL;
