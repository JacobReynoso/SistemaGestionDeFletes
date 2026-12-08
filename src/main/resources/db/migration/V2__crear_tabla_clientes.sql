-- Clientes de la transportista: empresas o particulares (RF-04)
CREATE TABLE clientes (
    id           BIGSERIAL    PRIMARY KEY,
    razon_social VARCHAR(150) NOT NULL,
    rfc          VARCHAR(13)  NOT NULL,
    contacto     VARCHAR(120),
    telefono     VARCHAR(20),
    email        VARCHAR(120),
    tipo         VARCHAR(20)  NOT NULL,
    activo       BOOLEAN      NOT NULL DEFAULT TRUE,
    creado_en    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_clientes_rfc UNIQUE (rfc),
    CONSTRAINT ck_clientes_tipo CHECK (tipo IN ('EMPRESA', 'PARTICULAR'))
);

CREATE INDEX ix_clientes_activo ON clientes (activo);
