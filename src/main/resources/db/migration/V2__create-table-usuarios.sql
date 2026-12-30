-- IF NOT EXISTS: en algunas instalaciones Hibernate ya había creado esta tabla.
CREATE TABLE IF NOT EXISTS usuarios (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    login VARCHAR(255) NOT NULL UNIQUE,
    clave VARCHAR(255) NOT NULL
);
