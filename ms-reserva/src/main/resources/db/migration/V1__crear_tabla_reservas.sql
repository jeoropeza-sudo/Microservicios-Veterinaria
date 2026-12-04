CREATE TABLE IF NOT EXISTS reservas (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nombre_cliente VARCHAR(255),
    email_cliente VARCHAR(255),
    nombre_mascota VARCHAR(255),
    servicio VARCHAR(255),
    fecha VARCHAR(255),
    hora VARCHAR(255),
    estado VARCHAR(255),
    CONSTRAINT pk_reservas PRIMARY KEY (id)
);
