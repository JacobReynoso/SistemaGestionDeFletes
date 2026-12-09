-- Rol OPERADOR y vínculo de los usuarios CLIENTE / OPERADOR con su registro (RF-02, RF-07)
ALTER TABLE usuarios DROP CONSTRAINT ck_usuarios_rol;
ALTER TABLE usuarios
    ADD COLUMN cliente_id  BIGINT,
    ADD COLUMN operador_id BIGINT,
    ADD CONSTRAINT fk_usuarios_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id),
    ADD CONSTRAINT fk_usuarios_operador FOREIGN KEY (operador_id) REFERENCES operadores (id),
    ADD CONSTRAINT uk_usuarios_operador UNIQUE (operador_id),
    ADD CONSTRAINT ck_usuarios_rol CHECK (rol IN ('ADMIN', 'DISPATCHER', 'CLIENTE', 'CONTADOR', 'OPERADOR')),
    -- Un CLIENTE siempre está ligado a un cliente y un OPERADOR a un operador; los demás roles a ninguno
    ADD CONSTRAINT ck_usuarios_vinculo CHECK (
        (rol = 'CLIENTE'  AND cliente_id IS NOT NULL AND operador_id IS NULL) OR
        (rol = 'OPERADOR' AND operador_id IS NOT NULL AND cliente_id IS NULL) OR
        (rol IN ('ADMIN', 'DISPATCHER', 'CONTADOR') AND cliente_id IS NULL AND operador_id IS NULL));

-- Cotizaciones (RF-05 a RF-07). Los precios de la tarifa se copian para conservar el historial
-- aunque la tarifa cambie después.
CREATE SEQUENCE cotizacion_folio_seq;

CREATE TABLE cotizaciones (
    id             BIGSERIAL     PRIMARY KEY,
    folio          VARCHAR(20)   NOT NULL,
    cliente_id     BIGINT        NOT NULL,
    ruta_id        BIGINT        NOT NULL,
    tipo_unidad    VARCHAR(20)   NOT NULL,
    tipo_carga     VARCHAR(30)   NOT NULL,
    peso_kg        NUMERIC(10,2) NOT NULL,
    distancia_km   NUMERIC(8,2)  NOT NULL,
    precio_base    NUMERIC(10,2) NOT NULL,
    precio_por_km  NUMERIC(10,2) NOT NULL,
    monto          NUMERIC(12,2) NOT NULL,
    estado         VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',
    fecha          TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_cotizaciones_folio UNIQUE (folio),
    CONSTRAINT fk_cotizaciones_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id),
    CONSTRAINT fk_cotizaciones_ruta FOREIGN KEY (ruta_id) REFERENCES rutas (id),
    CONSTRAINT ck_cotizaciones_tipo_unidad CHECK (tipo_unidad IN ('TRACTOCAMION', 'TORTON', 'RABON', 'PICKUP')),
    CONSTRAINT ck_cotizaciones_tipo_carga CHECK (tipo_carga IN ('GENERAL', 'AGRICOLA', 'PERECEDERA', 'MATERIAL_CONSTRUCCION', 'MUDANZA')),
    CONSTRAINT ck_cotizaciones_estado CHECK (estado IN ('PENDIENTE', 'CONFIRMADA', 'CANCELADA')),
    CONSTRAINT ck_cotizaciones_valores CHECK (peso_kg > 0 AND monto >= 0)
);

CREATE INDEX ix_cotizaciones_cliente ON cotizaciones (cliente_id);

-- Servicios de flete: se crean al confirmar una cotización (RF-08). Relación 1 a 1 con la cotización.
CREATE SEQUENCE servicio_folio_seq;

CREATE TABLE servicios (
    id                      BIGSERIAL     PRIMARY KEY,
    folio                   VARCHAR(20)   NOT NULL,
    cotizacion_id           BIGINT        NOT NULL,
    cliente_id              BIGINT        NOT NULL,
    estado                  VARCHAR(20)   NOT NULL,
    fecha_carga             TIMESTAMP     NOT NULL,
    fecha_entrega_estimada  TIMESTAMP     NOT NULL,
    costo_total             NUMERIC(12,2) NOT NULL,
    creado_en               TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_servicios_folio UNIQUE (folio),
    CONSTRAINT uk_servicios_cotizacion UNIQUE (cotizacion_id),
    CONSTRAINT fk_servicios_cotizacion FOREIGN KEY (cotizacion_id) REFERENCES cotizaciones (id),
    CONSTRAINT fk_servicios_cliente FOREIGN KEY (cliente_id) REFERENCES clientes (id),
    CONSTRAINT ck_servicios_estado CHECK (estado IN ('CONFIRMADO', 'ASIGNADO', 'EN_TRANSITO', 'INCIDENCIA', 'ENTREGADO', 'FACTURADO', 'CANCELADO')),
    CONSTRAINT ck_servicios_fechas CHECK (fecha_entrega_estimada > fecha_carga)
);

CREATE INDEX ix_servicios_cliente ON servicios (cliente_id);
CREATE INDEX ix_servicios_estado ON servicios (estado);
