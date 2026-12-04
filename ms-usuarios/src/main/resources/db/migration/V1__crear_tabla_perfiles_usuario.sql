CREATE TABLE IF NOT EXISTS perfiles_usuario (
    id BIGINT NOT NULL AUTO_INCREMENT,
    id_auth INT NOT NULL,
    email VARCHAR(255) NOT NULL,
    rol VARCHAR(255) NOT NULL,
    run VARCHAR(255),
    nombre VARCHAR(255),
    apellidos VARCHAR(255),
    fecha_nacimiento DATE,
    region VARCHAR(255),
    comuna VARCHAR(255),
    direccion VARCHAR(500),
    fecha_creacion DATETIME(6) NOT NULL,
    fecha_actualizacion DATETIME(6) NOT NULL,
    CONSTRAINT pk_perfiles_usuario PRIMARY KEY (id),
    CONSTRAINT uk_perfil_id_auth UNIQUE (id_auth),
    CONSTRAINT uk_perfil_email UNIQUE (email)
);
