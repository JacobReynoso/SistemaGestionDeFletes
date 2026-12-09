-- Mantenimientos preventivos y correctivos por unidad (RF-18)
CREATE TABLE mantenimientos (
    id                BIGSERIAL     PRIMARY KEY,
    unidad_id         BIGINT        NOT NULL,
    tipo              VARCHAR(20)   NOT NULL,
    descripcion       VARCHAR(255)  NOT NULL,
    fecha_programada  DATE          NOT NULL,
    kilometraje       INTEGER,
    costo             NUMERIC(10,2),
    estado            VARCHAR(20)   NOT NULL DEFAULT 'PROGRAMADO',
    CONSTRAINT fk_mantenimientos_unidad FOREIGN KEY (unidad_id) REFERENCES unidades (id),
    CONSTRAINT ck_mantenimientos_tipo CHECK (tipo IN ('PREVENTIVO', 'CORRECTIVO')),
    CONSTRAINT ck_mantenimientos_estado CHECK (estado IN ('PROGRAMADO', 'EN_PROCESO', 'COMPLETADO', 'CANCELADO')),
    CONSTRAINT ck_mantenimientos_kilometraje CHECK (kilometraje IS NULL OR kilometraje >= 0),
    CONSTRAINT ck_mantenimientos_costo CHECK (costo IS NULL OR costo >= 0)
);

CREATE INDEX ix_mantenimientos_unidad ON mantenimientos (unidad_id);
CREATE INDEX ix_mantenimientos_estado_fecha ON mantenimientos (estado, fecha_programada);
