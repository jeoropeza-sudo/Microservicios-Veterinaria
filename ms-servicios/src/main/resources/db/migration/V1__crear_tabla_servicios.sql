CREATE TABLE IF NOT EXISTS servicios (
    codigo VARCHAR(255) NOT NULL,
    nombre VARCHAR(255),
    categoria VARCHAR(255),
    especie VARCHAR(255),
    duracion VARCHAR(255),
    precio INT,
    imagen VARCHAR(255),
    detalle VARCHAR(255),
    CONSTRAINT pk_servicios PRIMARY KEY (codigo)
);
