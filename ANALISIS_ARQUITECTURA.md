# Análisis de Arquitectura: Proyecto `msa_food_fast`

Este documento detalla la estructura, tecnologías y patrones aplicados en el proyecto de microservicios de comida rápida para su replicación en nuevos entornos.

## 1. Stack Tecnológico

| Componente | Tecnología | Versión |
| :--- | :--- | :--- |
| **Lenguaje** | Java (OpenJDK) | 21 (LTS) |
| **Framework Backend** | Quarkus | 3.8.5 (LTS) |
| **Base de Datos** | PostgreSQL | 15+ (Puerto 5433) |
| **Persistencia** | Hibernate ORM | Panache (Active Record/Repository) |
| **Gestión Dependencias** | Maven | 3.x |
| **Documentación API** | OpenAPI / Swagger UI | SmallRye |
| **Librerías Clave** | Lombok, Jackson, REST Client | - |

---

## 2. Arquitectura de Microservicios

El sistema sigue un modelo de **microservicios desacoplados** con persistencia en una base de datos centralizada pero segregada lógicamente.

### Resumen de Servicios

| Microservicio | Responsabilidad (Dominio) | Puerto | Comunicación |
| :--- | :--- | :--- | :--- |
| `atencion-sl` | Gestión de Clientes, Pedidos, Productos y Mesas. | `8081` | REST Client (Emisor) |
| `cocina-sl` | Gestión de Órdenes de Cocina y flujo de preparación. | `8082` | REST Server (Receptor) |

### Patrones Aplicados
- **Database-per-service (Lógico):** Cada servicio gestiona sus propias tablas. `cocina-sl` no tiene FK físicas hacia `atencion-sl`, usa el `pedido_id` como referencia lógica.
- **Tolerancia a Fallos:** La comunicación entre servicios usa timeouts defensivos. Si el servicio de cocina no responde, el pedido se registra de todos modos (disponibilidad sobre consistencia inmediata).
- **Snapshotting:** El detalle del pedido guarda el precio del producto al momento de la compra para evitar inconsistencias por cambios futuros en el menú.

---

## 3. Organización del Código (Estructura de Carpetas)

El proyecto utiliza una estructura **Multi-módulo de Maven** dividida en 5 capas físicas por servicio para garantizar una separación total de responsabilidades.

```text
msa_food_fast/
├── pom.xml                   # BOM de Quarkus y versiones globales
├── atencion-sl/              # Agrupador del Microservicio de Atención
│   ├── atencion-controller   # Capa de entrada (REST, Config, Swagger)
│   ├── atencion-service      # Capa de Lógica de Negocio
│   ├── atencion-repository   # Capa de Acceso a Datos (Panache)
│   ├── atencion-entity       # Capa de Modelos de Base de Datos (JPA)
│   └── atencion-dto          # Capa de transferencia de datos (JSON)
├── cocina-sl/                # Agrupador del Microservicio de Cocina
│   └── (Misma estructura de 5 capas)
└── docs/                     # Diagramas UML y Documentación Técnica
```

### Propósito de Módulos Clave:
- **`-controller`**: Contiene los `Resource` (Endpoints) y el archivo `application.properties` con la configuración del entorno.
- **`-entity`**: Define el esquema de base de datos mediante anotaciones JPA.
- **`-repository`**: Implementa `PanacheRepository<Entity>` para operaciones CRUD rápidas.

---

## 4. Observabilidad y Calidad

- **Logging:** Integrado con el sistema nativo de Quarkus.
- **API UI:** Swagger UI activo en `/q/swagger-ui` para pruebas rápidas.
- **Reportes:** Generación de documentos PDF (funcionalidad implementada en `ReporteController`).
- **Scripts de BD:** Se incluyen archivos `_init.sql` para la creación de esquemas y carga de datos iniciales.

---

## 5. Checklist de Replicación (Paso a Paso)

Para replicar esta arquitectura en un nuevo proyecto, sigue estos pasos:

1. **Estructura Base:**
   - [ ] Crear un proyecto Maven con `packaging: pom`.
   - [ ] Definir el `quarkus-bom` en el `dependencyManagement`.

2. **Creación de Microservicios:**
   - [ ] Crear una carpeta para el servicio (ej: `inventario-sl`).
   - [ ] Dentro, crear los 5 módulos estándar (`controller`, `service`, `repository`, `entity`, `dto`).

3. **Configuración de Dependencias:**
   - [ ] El módulo `controller` debe depender de `service`.
   - [ ] El módulo `service` debe depender de `repository`.
   - [ ] El módulo `repository` debe depender de `entity`.
   - [ ] Todos pueden depender de `dto`.

4. **Configuración del Entorno:**
   - [ ] Definir el puerto único en `application.properties`.
   - [ ] Configurar el `datasource` de PostgreSQL.

5. **Comunicación REST:**
   - [ ] Si el servicio debe llamar a otro, definir una interfaz con `@RegisterRestClient` en el módulo que corresponda.

6. **Base de Datos:**
   - [ ] Configurar `quarkus.hibernate-orm.database.generation=update` para desarrollo inicial.
   - [ ] Crear scripts SQL para poblar datos maestros.
