# Sistema de Gestión para Empresa de Home Staging

Materia: Bases de Datos 1 | Periodo: 2026-1 | Estado: Completado

Aplicación de escritorio en **Java 21 + JavaFX** sobre **PostgreSQL 17** para gestionar el servicio de *home staging*: clientes, propiedades, proyectos, diseñadoras, fotógrafos, proveedores, artículos, pagos, reportes analíticos e importación masiva transaccional.

## Equipo de trabajo

- [Allan Becerra](https://github.com/becerrallan)
- [Bryan Grogan](https://github.com/BryanGrogan24)
- [Jeremy Llerena](https://github.com/AlexGamerylo)
- Martin Lema

## Capturas / Demo

![Dashboard principal — Sistema de Gestión Home Staging](docs/screenshots/main.png)

> [Portafolio principal](https://becerrallan.github.io) | [Guía técnica completa](docs/08_Guia_Tecnica_del_Proyecto.md)

## Funcionalidad

- [x] Estructura base del proyecto Maven, pool de conexiones HikariCP hacia PostgreSQL, entidades del dominio y capa DAO ([Commit `cc03f3a`](https://github.com/becerrallan/ProyectoBaseDeDatos/commit/cc03f3a))
- [x] Migración de la interfaz gráfica a JavaFX con vistas modulares CRUD, paginación, validaciones y tipos `ENUM` sincronizados entre PostgreSQL y Java ([Commit `6204624`](https://github.com/becerrallan/ProyectoBaseDeDatos/commit/6204624))
- [x] Triggers de reglas de negocio y auditoría (`ControlCambio`), funciones analíticas del dashboard en `PL/pgSQL` y carga masiva de archivos CSV ([Commit `29f6a4a`](https://github.com/becerrallan/ProyectoBaseDeDatos/commit/29f6a4a))
- [x] Funciones de búsqueda (`fn_buscar_*`), procedimientos almacenados de importación transaccional y respaldos autocontenidos de estructura y datos ([Commit `c39ad8a`](https://github.com/becerrallan/ProyectoBaseDeDatos/commit/c39ad8a))

## Tecnologías

`Java 21` | `JavaFX / Maven 3.9+` | `PostgreSQL 17 / PL/pgSQL` | `HikariCP`

## Ejecución

```bash
# Instrucciones paso a paso
git clone https://github.com/becerrallan/ProyectoBaseDeDatos.git
cd ProyectoBaseDeDatos

# 1. Crear y restaurar la base de datos en PostgreSQL 17 (usuario: postgres, clave: admin)
createdb -U postgres HomeStaging
psql -U postgres -d HomeStaging -f HomeStaging_Estructura.sql
# Alternativa con los 257 registros precargados:
# psql -U postgres -d HomeStaging -f HomeStaging_Backup_Inserts.sql

# 2. Compilar y ejecutar la aplicación JavaFX con Maven
mvn javafx:run
```

### Requisitos previos

| Componente | Versión |
|---|---|
| JDK | 21 |
| Apache Maven | 3.9 o superior |
| PostgreSQL | 17 |

### Detalles de restauración de base de datos

La aplicación se conecta a la base **`HomeStaging`** (con esas mayúsculas exactas) en `localhost:5432`, con el usuario `postgres` y la contraseña `admin` (configurado en [`ConexionDB.java`](src/main/java/org/example/Conexion/ConexionDB.java)).

Hay dos guiones de restauración y **se elige uno de los dos**, no ambos:

| Archivo | Qué deja | Cuándo usarlo |
|---|---|---|
| `HomeStaging_Estructura.sql` | Toda la estructura, **sin registros** | Para empezar con la base limpia y cargar los datos desde la aplicación |
| `HomeStaging_Backup_Inserts.sql` | Lo mismo más los 257 registros del proyecto | Para tener la base ya poblada de una vez |

Ambos son **autocontenidos e idénticos en estructura**: crean los 17 tipos `ENUM`, las 11 tablas, los 44 procedimientos almacenados, las 47 funciones y los 13 triggers. Ambos empiezan con `DROP SCHEMA public CASCADE`, por lo que pueden reejecutarse para reiniciar el esquema.

Si se restauró alguno de los respaldos anteriores, los scripts individuales en `sql/` no hacen falta (ya están incluidos), pero se conservan de forma idempotente:

| Script | Contenido |
|---|---|
| `sql/01_triggers_negocio.sql` | 3 triggers de regla de negocio y sus funciones |
| `sql/02_funciones_dashboard.sql` | 14 funciones de indicador y reporte |
| `sql/03_correccion_auditoria.sql` | Corrige el formato del campo `objeto` de la bitácora |
| `sql/04_funciones_busqueda.sql` | 10 funciones `fn_buscar_*` y procedimientos de diseñadora |
| `sql/05_procedimientos_importacion.sql` | 12 procedimientos de carga masiva del módulo Importar Datos |

## Métricas de Progreso

| Indicador | Valor |
|---|---|
| Commits totales | 30 |
| Issues/PRs fusionados | 0 / 1 (PR pendiente de integración en `docs/documentacion-y-capturas`) |
| Cobertura de pruebas | Validación funcional de módulos CRUD, transacción atómica, triggers y carga masiva de 257 registros |
| Última actualización | 2026-12-17 |

## Reflexión y Aprendizajes

- **Habilidades desarrolladas:** Diseño y normalización de bases de datos relacionales hasta 3FN en PostgreSQL 17, programación en `PL/pgSQL` (procedimientos almacenados, funciones de búsqueda, triggers de auditoría y negocio), gestión de conexiones con `HikariCP` y desarrollo de aplicaciones de escritorio en Java 21 con JavaFX.
- **Qué funcionó bien:** Centralizar la lógica de validación, auditoría e importación masiva dentro de procedimientos almacenados y una única transacción atómica (`TransaccionDAO.registrarProyectoCompleto()`), y migrar la interfaz desde Swing a JavaFX para lograr un dashboard y formularios CRUD consistentes.
- **Qué se podría mejorar:** Externalizar las credenciales de conexión en variables de entorno o archivo `.env` en lugar de valores fijos en `ConexionDB.java`, incorporar pruebas unitarias automatizadas con JUnit 5 sobre la capa DAO usando una base de pruebas y trabajar todas las integraciones futuras mediante ramas y Pull Requests.
- **Conceptos clave aplicados de la materia:** Modelo entidad-relación y relacional, normalización hasta Tercera Forma Normal (3FN), integridad referencial, tipos `ENUM`, transacciones ACID, disparadores (`triggers`), procedimientos almacenados y respaldo/restauración de bases de datos.

---

## Cargar los datos del proyecto

El módulo **Importar Datos** de la aplicación lee los archivos CSV derivados de la normalización y los guarda en la base:

1. Abrir la aplicación y entrar a **Importar Datos** en el menú lateral.
2. La carpeta [`datos/`](datos/) se detecta automáticamente si se ejecuta desde la raíz del proyecto; si no, seleccionarla con **Examinar**.
3. Marcar *Vaciar las tablas de negocio antes de importar* si se desea reemplazar los datos actuales.
4. Pulsar **Importar a la base de datos**.

Se cargan **257 registros** en las diez tablas siguiendo el orden de las claves foráneas dentro de **una sola transacción**: si un registro falla, se revierte toda la operación.

## Estructura del repositorio

```text
├── src/main/java/org/example/
│   ├── Conexion/          ConexionDB — pool HikariCP
│   ├── Model/Entity/      Las 11 entidades y sus 20 enums
│   ├── Model/DAO/         Acceso a datos (procedimientos almacenados)
│   ├── Controller/        Controladores
│   └── Views/             Interfaz JavaFX
│
├── datos/                 Los 10 archivos CSV normalizados
├── docs/                  Documentación, entregables y capturas
│   ├── screenshots/       Capturas de interfaz (main.png)
│   ├── pdf/               Entregables en PDF y anexo técnico
│   ├── 01..08_*.md        Documentos técnicos en Markdown
│   └── *.xlsx             Hojas de normalización
│
├── sql/                   Scripts modulares PL/pgSQL e historial
├── HomeStaging_Estructura.sql        Estructura completa, sin registros
└── HomeStaging_Backup_Inserts.sql    Estructura + los 257 registros del proyecto
```

## El modelo

11 tablas · 9 claves foráneas · 17 tipos `ENUM` · 44 procedimientos almacenados · 47 funciones · 13 triggers (10 de auditoría + 3 de negocio) · 1 proceso transaccional.

```text
cliente ──< propiedad ──< proyecto ──< proyecto_servicio ──< articulo
                             │                  │                │
                             └──< pago          fotografo      proveedor
                                              (opcional)      (opcional)
```

El detalle completo con diagrama entidad-relación y cardinalidades está en [`docs/04_Modelo_Relacional.md`](docs/04_Modelo_Relacional.md).

## Problemas frecuentes

- **`Filename too long` al clonar en Windows:** ejecutar `git clone -c core.longpaths=true https://github.com/becerrallan/ProyectoBaseDeDatos.git`.
- **`la autentificación password falló para el usuario postgres`:** ajustar la contraseña en PostgreSQL (`ALTER USER postgres WITH PASSWORD 'admin';`) o actualizar [`ConexionDB.java`](src/main/java/org/example/Conexion/ConexionDB.java).
- **`database "HomeStaging" does not exist`:** crear la base respetando mayúsculas (`HomeStaging`).
