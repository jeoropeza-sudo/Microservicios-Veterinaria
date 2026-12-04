CREATE TABLE IF NOT EXISTS ordenes (
    id BIGINT NOT NULL AUTO_INCREMENT,
    cliente_id INT NOT NULL,
    email_cliente VARCHAR(255) NOT NULL,
    fecha_creacion DATETIME(6) NOT NULL,
    estado VARCHAR(255) NOT NULL,
    total DECIMAL(12, 2) NOT NULL,
    CONSTRAINT pk_ordenes PRIMARY KEY (id)
);

CREATE TABLE IF NOT EXISTS orden_detalles (
    orden_id BIGINT NOT NULL,
    posicion INT NOT NULL,
    codigo_producto VARCHAR(255) NOT NULL,
    nombre_producto VARCHAR(255) NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(12, 2) NOT NULL,
    subtotal DECIMAL(12, 2) NOT NULL,
    CONSTRAINT pk_orden_detalles PRIMARY KEY (orden_id, posicion),
    CONSTRAINT fk_orden_detalles_orden
        FOREIGN KEY (orden_id) REFERENCES ordenes (id)
);

CREATE TABLE IF NOT EXISTS comprobantes_prueba (
    id BIGINT NOT NULL AUTO_INCREMENT,
    orden_id BIGINT NOT NULL,
    cliente_id INT NOT NULL,
    email_cliente VARCHAR(255) NOT NULL,
    codigo_prueba VARCHAR(255) NOT NULL,
    tipo_documento VARCHAR(255) NOT NULL,
    estado_emision VARCHAR(255) NOT NULL,
    fecha_emision DATETIME(6) NOT NULL,
    emisor_razon_social VARCHAR(255) NOT NULL,
    emisor_rut VARCHAR(255) NOT NULL,
    neto DECIMAL(12, 2) NOT NULL,
    tasa_iva DECIMAL(5, 4) NOT NULL,
    iva DECIMAL(12, 2) NOT NULL,
    total DECIMAL(12, 2) NOT NULL,
    CONSTRAINT pk_comprobantes_prueba PRIMARY KEY (id),
    CONSTRAINT uk_comprobante_prueba_orden UNIQUE (orden_id),
    CONSTRAINT uk_comprobantes_prueba_codigo UNIQUE (codigo_prueba)
);
