-- Flota: unidades motrices y remolques (RF-15, RF-16)
CREATE TABLE unidades (
    id            BIGSERIAL     PRIMARY KEY,
    num_economico VARCHAR(20)   NOT NULL,
    placas        VARCHAR(10)   NOT NULL,
    marca         VARCHAR(60)   NOT NULL,
    modelo        VARCHAR(60)   NOT NULL,
    anio          INTEGER       NOT NULL,
    tipo          VARCHAR(20)   NOT NULL,
    capacidad_kg  NUMERIC(10,2) NOT NULL,
    estatus       VARCHAR(20)   NOT NULL DEFAULT 'DISPONIBLE',
    CONSTRAINT uk_unidades_num_economico UNIQUE (num_economico),
    CONSTRAINT uk_unidades_placas UNIQUE (placas),
    CONSTRAINT ck_unidades_tipo CHECK (tipo IN ('TRACTOCAMION', 'TORTON', 'RABON', 'PICKUP')),
    CONSTRAINT ck_unidades_estatus CHECK (estatus IN ('DISPONIBLE', 'EN_SERVICIO', 'EN_MANTENIMIENTO', 'BAJA')),
    CONSTRAINT ck_unidades_capacidad CHECK (capacidad_kg > 0)
);

CREATE TABLE remolques (
    id            BIGSERIAL     PRIMARY KEY,
    num_economico VARCHAR(20)   NOT NULL,
    placas        VARCHAR(10)   NOT NULL,
    tipo          VARCHAR(20)   NOT NULL,
    capacidad_kg  NUMERIC(10,2) NOT NULL,
    estatus       VARCHAR(20)   NOT NULL DEFAULT 'DISPONIBLE',
    unidad_id     BIGINT,
    CONSTRAINT uk_remolques_num_economico UNIQUE (num_economico),
    -- Una unidad arrastra como máximo un remolque (relación 1 a 0..1)
    CONSTRAINT uk_remolques_unidad UNIQUE (unidad_id),
    CONSTRAINT fk_remolques_unidad FOREIGN KEY (unidad_id) REFERENCES unidades (id),
    CONSTRAINT ck_remolques_tipo CHECK (tipo IN ('CAJA_SECA', 'REFRIGERADA', 'PLATAFORMA')),
    CONSTRAINT ck_remolques_estatus CHECK (estatus IN ('DISPONIBLE', 'EN_SERVICIO', 'EN_MANTENIMIENTO', 'BAJA')),
    CONSTRAINT ck_remolques_capacidad CHECK (capacidad_kg > 0)
);
