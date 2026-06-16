# Sistema de Alquiler de Vehículos e Inmuebles (`rental-system`)

Plataforma interna (no pública) para la gestión de alquileres de vehículos y arrendamientos de
inmuebles desde una sola aplicación. Solo acceden empleados (agentes, admins) autenticados vía
Keycloak. Construido con **arquitectura de microservicios**.

## Stack

- **Backend:** Java 21 · Quarkus 3.8.5 · Hibernate ORM Panache · PostgreSQL 15 (puerto 5433)
- **Auth:** Keycloak 24 (OIDC) — el sistema no almacena contraseñas
- **Mensajería:** RabbitMQ + SmallRye Reactive Messaging (exchange `rental.events`, topic)
- **Frontend:** Angular 21 · Angular Material · NgRx · keycloak-angular · Chart.js
- **Infra:** Docker Compose · Traefik (gateway) · MinIO (S3) · pgAdmin

## Microservicios

| Servicio | Puerto | BD |
|---|---|---|
| ms-auth | 8081 | db_auth |
| ms-clientes | 8082 | db_clientes |
| ms-vehiculos | 8083 | db_vehiculos |
| ms-alquileres-v | 8084 | db_alquileres_v |
| ms-inmuebles | 8085 | db_inmuebles |
| ms-arrendamientos | 8086 | db_arrendamientos |
| ms-pagos | 8087 | db_pagos |
| ms-notificaciones | 8088 | db_notif |
| ms-auditoria | 8089 | db_audit |
| ms-config | 8090 | db_config |

## Documentación

- [`docs/project-spec.md`](docs/project-spec.md) — visión global, stack, contratos, reglas de negocio.
- [`docs/database-spec.md`](docs/database-spec.md) — modelo de datos (27 tablas, enums, relaciones).
- [`docs/schema_full.sql`](docs/schema_full.sql) — schema completo PostgreSQL + seeds.
- [`AGENT-PROMPT.md`](AGENT-PROMPT.md) — metodología de desarrollo (Spec-Driven, módulo a módulo).
- [`docs/modules/`](docs/modules) — una spec de desarrollo por módulo.

## Seguimiento (archivos vivos)

- [`PROGRESS.md`](PROGRESS.md) — tablero de estados por módulo.
- [`tasks.md`](tasks.md) — seguimiento maestro (estado, bitácora, mejoras).
- [`lessons.md`](lessons.md) — lecciones aprendidas (síntoma → causa → regla).

## Metodología

Desarrollo **Spec-Driven**, **un módulo a la vez** (1 microservicio + su feature Angular) en orden de
dependencias, con **doble compuerta humana** por módulo (aprobación de spec y CONCLUIDO) y pruebas
acumulativas. Detalle completo en [`AGENT-PROMPT.md`](AGENT-PROMPT.md).
