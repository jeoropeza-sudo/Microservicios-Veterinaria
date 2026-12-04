CREATE TABLE IF NOT EXISTS productos (
    codigo VARCHAR(50) NOT NULL,
    nombre VARCHAR(255),
    categoria VARCHAR(255),
    principio VARCHAR(255),
    presentacion VARCHAR(255),
    especie VARCHAR(255),
    stock INT,
    precio INT,
    imagen VARCHAR(500),
    detalle VARCHAR(1000),
    CONSTRAINT pk_productos PRIMARY KEY (codigo)
);
