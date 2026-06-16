-- Módulo 02 — Auth. Roles, permisos, usuarios y sesiones.
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ── Roles y permisos ─────────────────────────────────────────
CREATE TABLE roles (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    nombre      VARCHAR(60)  NOT NULL UNIQUE,
    descripcion TEXT,
    activo      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE permisos (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    modulo      VARCHAR(60)  NOT NULL,
    accion      VARCHAR(60)  NOT NULL,
    descripcion TEXT,
    UNIQUE (modulo, accion)
);

CREATE TABLE roles_permisos (
    rol_id     UUID NOT NULL REFERENCES roles(id)    ON DELETE CASCADE,
    permiso_id UUID NOT NULL REFERENCES permisos(id) ON DELETE CASCADE,
    PRIMARY KEY (rol_id, permiso_id)
);

-- ── Usuarios (identidad local; password vive en Keycloak) ────
CREATE TABLE usuarios (
    id            UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    rol_id        UUID         NOT NULL REFERENCES roles(id),
    keycloak_sub  VARCHAR(255) NOT NULL UNIQUE,
    nombre        VARCHAR(100) NOT NULL,
    apellido      VARCHAR(100) NOT NULL,
    email         VARCHAR(254) NOT NULL UNIQUE,
    telefono      VARCHAR(20),
    foto_url      TEXT,
    activo        BOOLEAN      NOT NULL DEFAULT TRUE,
    ultimo_acceso TIMESTAMPTZ,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_usuarios_keycloak ON usuarios(keycloak_sub);
CREATE INDEX idx_usuarios_email    ON usuarios(email);
CREATE INDEX idx_usuarios_rol      ON usuarios(rol_id);

-- ip_address como TEXT (en schema_full es INET; TEXT por compatibilidad con el ORM).
CREATE TABLE sesiones_usuario (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    usuario_id  UUID        NOT NULL REFERENCES usuarios(id) ON DELETE CASCADE,
    ip_address  TEXT,
    user_agent  TEXT,
    iniciada_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    cerrada_at  TIMESTAMPTZ,
    activa      BOOLEAN     NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_sesiones_usuario ON sesiones_usuario(usuario_id);

-- ── Seeds: roles ─────────────────────────────────────────────
INSERT INTO roles (nombre, descripcion) VALUES
    ('super_admin',      'Acceso total al sistema'),
    ('admin',            'Administrador general'),
    ('agente_vehiculos', 'Gestión de alquiler de vehículos'),
    ('agente_inmuebles', 'Gestión de arrendamientos'),
    ('agente_cobranzas', 'Gestión de pagos y mora'),
    ('supervisor',       'Supervisión y reportes');

-- ── Seeds: permisos ──────────────────────────────────────────
INSERT INTO permisos (modulo, accion, descripcion) VALUES
    ('clientes',     'ver',      'Ver lista y detalle de clientes'),
    ('clientes',     'crear',    'Registrar nuevos clientes'),
    ('clientes',     'editar',   'Modificar datos de clientes'),
    ('clientes',     'eliminar', 'Desactivar clientes'),
    ('vehiculos',    'ver',      'Ver vehículos'),
    ('vehiculos',    'crear',    'Registrar vehículos'),
    ('vehiculos',    'editar',   'Modificar vehículos'),
    ('vehiculos',    'eliminar', 'Dar de baja vehículos'),
    ('alquileres_v', 'ver',      'Ver alquileres de vehículo'),
    ('alquileres_v', 'crear',    'Crear alquileres de vehículo'),
    ('alquileres_v', 'editar',   'Modificar alquileres de vehículo'),
    ('alquileres_v', 'cerrar',   'Cerrar y finalizar alquileres'),
    ('inmuebles',    'ver',      'Ver inmuebles'),
    ('inmuebles',    'crear',    'Registrar inmuebles'),
    ('inmuebles',    'editar',   'Modificar inmuebles'),
    ('inmuebles',    'eliminar', 'Dar de baja inmuebles'),
    ('arrend',       'ver',      'Ver arrendamientos'),
    ('arrend',       'crear',    'Crear arrendamientos'),
    ('arrend',       'editar',   'Modificar arrendamientos'),
    ('arrend',       'cerrar',   'Finalizar arrendamientos'),
    ('pagos',        'ver',      'Ver registros de pago'),
    ('pagos',        'crear',    'Registrar pagos'),
    ('pagos',        'anular',   'Anular pagos'),
    ('reportes',     'ver',      'Ver reportes y dashboard'),
    ('configuracion','editar',   'Editar configuración del sistema');

-- ── Seeds: roles_permisos (matriz aprobada en GATE 1) ────────
-- super_admin y admin: todos los permisos
INSERT INTO roles_permisos (rol_id, permiso_id)
SELECT r.id, p.id FROM roles r CROSS JOIN permisos p
WHERE r.nombre IN ('super_admin', 'admin');

-- agente_vehiculos: vehiculos:* + alquileres_v:* + clientes:(ver,crear,editar)
INSERT INTO roles_permisos (rol_id, permiso_id)
SELECT r.id, p.id FROM roles r, permisos p
WHERE r.nombre = 'agente_vehiculos'
  AND ( p.modulo IN ('vehiculos', 'alquileres_v')
        OR (p.modulo = 'clientes' AND p.accion IN ('ver', 'crear', 'editar')) );

-- agente_inmuebles: inmuebles:* + arrend:* + clientes:(ver,crear,editar)
INSERT INTO roles_permisos (rol_id, permiso_id)
SELECT r.id, p.id FROM roles r, permisos p
WHERE r.nombre = 'agente_inmuebles'
  AND ( p.modulo IN ('inmuebles', 'arrend')
        OR (p.modulo = 'clientes' AND p.accion IN ('ver', 'crear', 'editar')) );

-- agente_cobranzas: pagos:* + lecturas de clientes/arrend/alquileres_v
INSERT INTO roles_permisos (rol_id, permiso_id)
SELECT r.id, p.id FROM roles r, permisos p
WHERE r.nombre = 'agente_cobranzas'
  AND ( p.modulo = 'pagos'
        OR (p.modulo = 'clientes' AND p.accion = 'ver')
        OR (p.modulo = 'arrend' AND p.accion = 'ver')
        OR (p.modulo = 'alquileres_v' AND p.accion = 'ver') );

-- supervisor: todos los permisos de acción 'ver' (incluye reportes:ver)
INSERT INTO roles_permisos (rol_id, permiso_id)
SELECT r.id, p.id FROM roles r, permisos p
WHERE r.nombre = 'supervisor' AND p.accion = 'ver';
