-- Módulo 10 — Auditoría. Bitácora central. datos_ant/datos_nuevo en JSONB; ip_address como VARCHAR.
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

CREATE TABLE auditoria (
    id          UUID         PRIMARY KEY DEFAULT uuid_generate_v4(),
    usuario_id  UUID,
    tabla       VARCHAR(80)  NOT NULL,
    registro_id UUID         NOT NULL,
    accion      VARCHAR(40)  NOT NULL,
    datos_ant   JSONB,
    datos_nuevo JSONB,
    ip_address  VARCHAR(45),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_auditoria_tabla   ON auditoria(tabla, registro_id);
CREATE INDEX idx_auditoria_usuario ON auditoria(usuario_id);
CREATE INDEX idx_auditoria_accion  ON auditoria(accion);
CREATE INDEX idx_auditoria_fecha   ON auditoria(created_at);
