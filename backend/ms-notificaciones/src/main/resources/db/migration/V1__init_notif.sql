-- Módulo 09 — Notificaciones. Enums como VARCHAR. Sin FK a otras BD (clientes).
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE notificaciones (
    id            UUID         PRIMARY KEY DEFAULT uuid_generate_v4(),
    cliente_id    UUID         NOT NULL,
    canal         VARCHAR(20)  NOT NULL,
    tipo_origen   VARCHAR(30),
    referencia_id UUID,
    asunto        VARCHAR(200),
    mensaje       TEXT         NOT NULL,
    estado        VARCHAR(20)  NOT NULL DEFAULT 'pendiente',
    intentos      INT          NOT NULL DEFAULT 0,
    enviado_at    TIMESTAMPTZ,
    error_detalle TEXT,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_notif_cliente ON notificaciones(cliente_id);
CREATE INDEX idx_notif_estado  ON notificaciones(estado);
CREATE INDEX idx_notif_canal   ON notificaciones(canal);
