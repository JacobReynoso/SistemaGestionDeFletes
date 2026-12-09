-- Cancelación de servicios (RF-13): motivo y fecha, y evento CANCELACION en la bitácora.
ALTER TABLE servicios
    ADD COLUMN motivo_cancelacion VARCHAR(300),
    ADD COLUMN fecha_cancelacion  TIMESTAMP,
    ADD CONSTRAINT ck_servicios_cancelacion CHECK (
        estado <> 'CANCELADO' OR (motivo_cancelacion IS NOT NULL AND fecha_cancelacion IS NOT NULL));

ALTER TABLE seguimientos DROP CONSTRAINT ck_seguimientos_evento;
ALTER TABLE seguimientos ADD CONSTRAINT ck_seguimientos_evento CHECK (
    evento IN ('SALIDA', 'EN_RUTA', 'LLEGADA', 'INCIDENCIA', 'REANUDACION', 'ENTREGA', 'CANCELACION'));

-- Facturas (RF-22) y su pago (RF-23). El sistema registra la factura; el timbrado
-- ante el SAT queda fuera del alcance, por lo que el folio fiscal es un UUID generado.
CREATE TABLE facturas (
    id               BIGSERIAL     PRIMARY KEY,
    folio_fiscal     VARCHAR(36)   NOT NULL,
    servicio_id      BIGINT        NOT NULL,
    fecha            TIMESTAMP     NOT NULL,
    subtotal         NUMERIC(12,2) NOT NULL,
    iva              NUMERIC(12,2) NOT NULL,
    total            NUMERIC(12,2) NOT NULL,
    estado           VARCHAR(20)   NOT NULL DEFAULT 'PENDIENTE',
    forma_pago       VARCHAR(20),
    fecha_pago       TIMESTAMP,
    referencia_pago  VARCHAR(100),
    CONSTRAINT uk_facturas_folio_fiscal UNIQUE (folio_fiscal),
    -- Un servicio se factura una sola vez
    CONSTRAINT uk_facturas_servicio UNIQUE (servicio_id),
    CONSTRAINT fk_facturas_servicio FOREIGN KEY (servicio_id) REFERENCES servicios (id),
    CONSTRAINT ck_facturas_estado CHECK (estado IN ('PENDIENTE', 'PAGADA')),
    CONSTRAINT ck_facturas_forma_pago CHECK (forma_pago IS NULL OR forma_pago IN ('TRANSFERENCIA', 'EFECTIVO')),
    CONSTRAINT ck_facturas_importes CHECK (subtotal >= 0 AND iva >= 0 AND total = subtotal + iva),
    CONSTRAINT ck_facturas_pago CHECK (estado <> 'PAGADA' OR (forma_pago IS NOT NULL AND fecha_pago IS NOT NULL))
);

CREATE INDEX ix_facturas_estado ON facturas (estado);
