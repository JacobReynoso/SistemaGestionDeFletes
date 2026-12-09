-- Operación del servicio (RF-09 a RF-11, RF-14): asignación de unidad y operador,
-- bitácora de seguimiento (salida, en ruta, llegada, incidencia, reanudación) y entrega.
ALTER TABLE servicios
    ADD COLUMN unidad_id             BIGINT,
    ADD COLUMN operador_id           BIGINT,
    ADD COLUMN fecha_entrega_real    TIMESTAMP,
    ADD COLUMN recibido_por          VARCHAR(120),
    ADD COLUMN observaciones_entrega VARCHAR(500),
    ADD COLUMN evidencia_url         VARCHAR(500),
    ADD CONSTRAINT fk_servicios_unidad FOREIGN KEY (unidad_id) REFERENCES unidades (id),
    ADD CONSTRAINT fk_servicios_operador FOREIGN KEY (operador_id) REFERENCES operadores (id),
    -- Desde ASIGNADO el servicio siempre tiene unidad y operador
    ADD CONSTRAINT ck_servicios_asignacion CHECK (
        estado IN ('CONFIRMADO', 'CANCELADO') OR (unidad_id IS NOT NULL AND operador_id IS NOT NULL)),
    -- Un servicio entregado o facturado tiene los datos de la entrega
    ADD CONSTRAINT ck_servicios_entrega CHECK (
        estado NOT IN ('ENTREGADO', 'FACTURADO') OR (fecha_entrega_real IS NOT NULL AND recibido_por IS NOT NULL));

-- Índices para la validación de solapamiento de fechas
CREATE INDEX ix_servicios_unidad_fechas ON servicios (unidad_id, fecha_carga, fecha_entrega_estimada);
CREATE INDEX ix_servicios_operador_fechas ON servicios (operador_id, fecha_carga, fecha_entrega_estimada);

CREATE TABLE seguimientos (
    id             BIGSERIAL    PRIMARY KEY,
    servicio_id    BIGINT       NOT NULL,
    fecha_hora     TIMESTAMP    NOT NULL,
    evento         VARCHAR(20)  NOT NULL,
    ubicacion      VARCHAR(150) NOT NULL,
    latitud        NUMERIC(9,6),
    longitud       NUMERIC(9,6),
    descripcion    VARCHAR(500),
    registrado_por VARCHAR(120) NOT NULL,
    CONSTRAINT fk_seguimientos_servicio FOREIGN KEY (servicio_id) REFERENCES servicios (id),
    CONSTRAINT ck_seguimientos_evento CHECK (evento IN ('SALIDA', 'EN_RUTA', 'LLEGADA', 'INCIDENCIA', 'REANUDACION', 'ENTREGA')),
    CONSTRAINT ck_seguimientos_latitud CHECK (latitud IS NULL OR latitud BETWEEN -90 AND 90),
    CONSTRAINT ck_seguimientos_longitud CHECK (longitud IS NULL OR longitud BETWEEN -180 AND 180)
);

CREATE INDEX ix_seguimientos_servicio ON seguimientos (servicio_id, fecha_hora);
