# backend/

Aquí viven los microservicios Quarkus, uno por carpeta, a medida que cada módulo entra:

```
backend/
├── ms-config/          # Módulo 01
├── ms-auth/            # Módulo 02
├── ms-clientes/        # Módulo 03
├── ms-vehiculos/       # Módulo 04
├── ms-alquileres-v/    # Módulo 05
├── ms-inmuebles/       # Módulo 06
├── ms-arrendamientos/  # Módulo 07
├── ms-pagos/           # Módulo 08
├── ms-notificaciones/  # Módulo 09
└── ms-auditoria/       # Módulo 10
```

Cada microservicio sigue la estructura de `docs/project-spec.md` §4.2 y se construye con
**Java 21 + Quarkus 3.8.5**. El DDL de su base se versiona con **Flyway** (`src/main/resources/db/migration`)
y Hibernate usa `quarkus.hibernate-orm.database.generation=validate`.
