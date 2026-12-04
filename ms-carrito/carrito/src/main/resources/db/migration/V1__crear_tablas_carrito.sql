CREATE TABLE IF NOT EXISTS carritos (
    id BIGINT NOT NULL AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    fecha_actualizacion DATETIME(6),
    CONSTRAINT pk_carritos PRIMARY KEY (id),
    CONSTRAINT uk_carritos_usuario_id UNIQUE (usuario_id)
);

CREATE TABLE IF NOT EXISTS items_carrito (
    id BIGINT NOT NULL AUTO_INCREMENT,
    tipo VARCHAR(255) NOT NULL,
    codigo VARCHAR(255) NOT NULL,
    nombre_producto VARCHAR(255) NOT NULL,
    precio_unitario DOUBLE NOT NULL,
    cantidad INT NOT NULL,
    detalle_json TEXT,
    carrito_id BIGINT,
    CONSTRAINT pk_items_carrito PRIMARY KEY (id),
    CONSTRAINT fk_items_carrito_carrito
        FOREIGN KEY (carrito_id) REFERENCES carritos (id)
);
