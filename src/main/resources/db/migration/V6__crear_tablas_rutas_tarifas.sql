-- Rutas troncales y tarifas por ruta y tipo de unidad con vigencia (RF-20, RF-21)
CREATE TABLE rutas (
    id                     BIGSERIAL    PRIMARY KEY,
    origen                 VARCHAR(120) NOT NULL,
    destino                VARCHAR(120) NOT NULL,
    distancia_km           NUMERIC(8,2) NOT NULL,
    tiempo_estimado_horas  NUMERIC(5,2) NOT NULL,
    activo                 BOOLEAN      NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_rutas_origen_destino UNIQUE (origen, destino),
    CONSTRAINT ck_rutas_distancia CHECK (distancia_km > 0),
    CONSTRAINT ck_rutas_tiempo CHECK (tiempo_estimado_horas > 0),
    CONSTRAINT ck_rutas_origen_destino CHECK (origen <> destino)
);

CREATE TABLE tarifas (
    id             BIGSERIAL     PRIMARY KEY,
    ruta_id        BIGINT        NOT NULL,
    tipo_unidad    VARCHAR(20)   NOT NULL,
    precio_por_km  NUMERIC(10,2) NOT NULL,
    precio_base    NUMERIC(10,2) NOT NULL,
    vigente_desde  DATE          NOT NULL,
    CONSTRAINT fk_tarifas_ruta FOREIGN KEY (ruta_id) REFERENCES rutas (id),
    CONSTRAINT uk_tarifas_ruta_tipo_vigencia UNIQUE (ruta_id, tipo_unidad, vigente_desde),
    CONSTRAINT ck_tarifas_tipo_unidad CHECK (tipo_unidad IN ('TRACTOCAMION', 'TORTON', 'RABON', 'PICKUP')),
    CONSTRAINT ck_tarifas_precios CHECK (precio_por_km >= 0 AND precio_base >= 0)
);
