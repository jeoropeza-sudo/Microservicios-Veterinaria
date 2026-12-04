CREATE TABLE IF NOT EXISTS Aute_Usuarios (
    id INT NOT NULL AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    rol VARCHAR(255) NOT NULL,
    CONSTRAINT pk_aute_usuarios PRIMARY KEY (id),
    CONSTRAINT uk_aute_usuarios_email UNIQUE (email)
);
