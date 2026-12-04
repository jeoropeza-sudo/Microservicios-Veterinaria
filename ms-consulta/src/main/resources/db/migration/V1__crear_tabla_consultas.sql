CREATE TABLE IF NOT EXISTS consultas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(255) NOT NULL,
    correo VARCHAR(255) NOT NULL,
    telefono VARCHAR(255),
    asunto VARCHAR(255) NOT NULL,
    mensaje TEXT NOT NULL,
    respondida BOOLEAN NOT NULL,
    fecha_creacion DATETIME(6) NOT NULL,
    CONSTRAINT pk_consultas PRIMARY KEY (id)
);
