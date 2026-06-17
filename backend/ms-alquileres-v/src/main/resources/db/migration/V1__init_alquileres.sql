-- Módulo 05 — Alquileres de vehículo. Enums como VARCHAR. Sin FK a otras BD (clientes/vehiculos/usuarios).
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE alquileres_vehiculo (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    cliente_id          UUID          NOT NULL,
    vehiculo_id         UUID          NOT NULL,
    usuario_id          UUID,
    fecha_inicio        DATE          NOT NULL,
    fecha_fin_prevista  DATE          NOT NULL,
    fecha_fin_real      DATE,
    precio_dia          NUMERIC(10,2) NOT NULL,
    deposito_cobrado    NUMERIC(10,2) NOT NULL DEFAULT 0,
    total_estimado      NUMERIC(12,2),
    total_final         NUMERIC(12,2),
    km_salida           INT           NOT NULL DEFAULT 0,
    km_retorno          INT,
    combustible_salida  NUMERIC(4,2),
    combustible_retorno NUMERIC(4,2),
    estado              VARCHAR(20)   NOT NULL DEFAULT 'reservado',
    lugar_entrega       VARCHAR(200),
    lugar_devolucion    VARCHAR(200),
    observaciones       TEXT,
    created_at          TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ   NOT NULL DEFAULT NOW(),
    CONSTRAINT ck_fechas_v CHECK (fecha_fin_prevista >= fecha_inicio),
    CONSTRAINT ck_km       CHECK (km_retorno IS NULL OR km_retorno >= km_salida)
);

CREATE INDEX idx_alq_v_cliente  ON alquileres_vehiculo(cliente_id);
CREATE INDEX idx_alq_v_vehiculo ON alquileres_vehiculo(vehiculo_id);
CREATE INDEX idx_alq_v_estado   ON alquileres_vehiculo(estado);
CREATE INDEX idx_alq_v_fechas   ON alquileres_vehiculo(fecha_inicio, fecha_fin_prevista);

CREATE TABLE contratos_vehiculo (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    alquiler_id     UUID        NOT NULL UNIQUE REFERENCES alquileres_vehiculo(id) ON DELETE CASCADE,
    nro_contrato    VARCHAR(40) NOT NULL UNIQUE,
    pdf_url         TEXT,
    firmado_cliente BOOLEAN     NOT NULL DEFAULT FALSE,
    firmado_agente  BOOLEAN     NOT NULL DEFAULT FALSE,
    firmado_at      TIMESTAMPTZ,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE cargos_adicionales_vehiculo (
    id             UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    alquiler_id    UUID          NOT NULL REFERENCES alquileres_vehiculo(id) ON DELETE CASCADE,
    concepto       VARCHAR(120)  NOT NULL,
    monto          NUMERIC(10,2) NOT NULL,
    motivo         TEXT,
    registrado_por UUID,
    created_at     TIMESTAMPTZ   NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_cargos_alquiler ON cargos_adicionales_vehiculo(alquiler_id);
