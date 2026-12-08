-- Operadores (choferes) y su licencia federal (RF-17)
CREATE TABLE operadores (
    id                BIGSERIAL    PRIMARY KEY,
    nombre            VARCHAR(120) NOT NULL,
    licencia_numero   VARCHAR(20)  NOT NULL,
    licencia_tipo     VARCHAR(1)   NOT NULL,
    licencia_vigencia DATE         NOT NULL,
    telefono          VARCHAR(20),
    activo            BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_operadores_licencia UNIQUE (licencia_numero),
    CONSTRAINT ck_operadores_licencia_tipo CHECK (licencia_tipo IN ('A', 'B', 'C', 'D', 'E', 'F'))
);

CREATE INDEX ix_operadores_vigencia ON operadores (licencia_vigencia);
