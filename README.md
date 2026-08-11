# Sistema de Gestión para Empresa de Home Staging

Proyecto final de **Base de Datos I** — Universidad de Especialidades Espíritu Santo.

Aplicación de escritorio en Java + JavaFX sobre PostgreSQL, para gestionar el servicio de
*home staging*: preparar y ambientar inmuebles para acelerar su venta o arriendo.

Integrantes: Allan Becerra · Bryan Grogan · Jeremy Llerena · Martin Lema

---

## Requisitos

| Componente | Versión |
|---|---|
| JDK | 21 |
| Apache Maven | 3.9 o superior |
| PostgreSQL | 17 |

---

## Puesta en marcha

### 1. Crear y restaurar la base de datos

La aplicación se conecta a la base **`HomeStaging`** (con esas mayúsculas exactas) en
`localhost:5432`, con el usuario `postgres` y la contraseña `admin`. Está configurado en
[`ConexionDB.java`](src/main/java/org/example/Conexion/ConexionDB.java).

Hay dos guiones de restauración y **se elige uno de los dos**, no los dos:

| Archivo | Qué deja | Cuándo usarlo |
|---|---|---|
| `HomeStaging_Estructura.sql` | Toda la estructura, **sin registros** | Para empezar con la base limpia y cargar los datos desde la aplicación |
| `HomeStaging_Backup_Inserts.sql` | Lo mismo más los 257 registros del proyecto | Para tener la base ya poblada de una vez |

Los dos son **autocontenidos e idénticos en estructura**: crean los 17 tipos `ENUM`, las 11
tablas, los 44 procedimientos almacenados, las 47 funciones y los 13 triggers. Ambos
empiezan con `DROP SCHEMA public CASCADE`, así que se pueden volver a ejecutar para dejar
la base como nueva.

Lo habitual es la primera opción: base vacía y luego cargar los datos con el módulo
**Importar Datos**, que es además la forma de comprobar que ese módulo funciona.

```bash
createdb -U postgres HomeStaging
psql -U postgres -d HomeStaging -f HomeStaging_Estructura.sql
```

O desde pgAdmin: crear la base `HomeStaging`, abrir el Query Tool sobre ella y ejecutar el
contenido del archivo elegido.

### 2. Aplicar los objetos adicionales

**Si restauraste el respaldo del punto anterior, este paso no hace falta:** el respaldo ya
incluye todos estos objetos. Los scripts se conservan por separado para poder aplicarlos
sobre una base que ya existe, y son idempotentes.

```bash
psql -U postgres -d HomeStaging -f sql/01_triggers_negocio.sql
psql -U postgres -d HomeStaging -f sql/02_funciones_dashboard.sql
psql -U postgres -d HomeStaging -f sql/03_correccion_auditoria.sql
psql -U postgres -d HomeStaging -f sql/04_funciones_busqueda.sql
psql -U postgres -d HomeStaging -f sql/05_procedimientos_importacion.sql
```

Qué instala cada uno:

| Script | Contenido |
|---|---|
| `01_triggers_negocio` | Los 3 triggers de regla de negocio y sus funciones |
| `02_funciones_dashboard` | 14 funciones de indicador y reporte |
| `03_correccion_auditoria` | Corrige el formato del campo `objeto` de la bitácora |
| `04_funciones_busqueda` | Las 10 funciones `fn_buscar_*` que usan los módulos, y los procedimientos `insertar_disenadora` / `eliminar_disenadora` |
| `05_procedimientos_importacion` | Los 12 procedimientos de carga masiva que invoca el módulo Importar Datos |

### 3. Ejecutar la aplicación

```bash
mvn javafx:run
```

---

## Cargar los datos del proyecto

El módulo **Importar Datos** de la aplicación lee los archivos derivados de la
normalización y los guarda en la base.

1. Abrir la aplicación y entrar a **Importar Datos** en el menú lateral.
2. La carpeta [`datos/`](datos/) se detecta automáticamente si se ejecuta desde la raíz
   del proyecto; si no, seleccionarla con **Examinar**.
3. Marcar *Vaciar las tablas de negocio antes de importar* si se quiere reemplazar los
   datos de ejemplo del backup por los del proyecto.
4. Pulsar **Importar a la base de datos**.

Se cargan **257 registros** en las diez tablas, en el orden que imponen las claves
foráneas y dentro de **una sola transacción**: si un registro falla, se revierte todo y la
base queda como estaba.

---

## Estructura del repositorio

```
├── src/main/java/org/example/
│   ├── Conexion/          ConexionDB — pool HikariCP
│   ├── Model/Entity/      Las 11 entidades y sus 20 enums
│   ├── Model/DAO/         Acceso a datos (procedimientos almacenados)
│   ├── Controller/        Controladores
│   └── Views/             Interfaz JavaFX
│
├── datos/                 Los 10 archivos CSV normalizados (lo que lee la aplicación)
│
├── docs/                  Documentación y entregables (ver docs/README.md)
│   ├── pdf/               Los entregables 3, 6 y 7 en PDF, más un anexo
│   ├── 01..07_*.md        Documentos fuente en Markdown
│   ├── Entregable_1_HomeStaging_NoNormalizado.xlsx
│   └── Entregable_2_HomeStaging_Normalizado_3FN.xlsx
│
├── sql/
│   ├── 01_triggers_negocio.sql       3 triggers de regla de negocio
│   ├── 02_funciones_dashboard.sql    5 indicadores + 7 reportes + 2 gráficos
│   ├── 03_correccion_auditoria.sql   Corrección del formato de la bitácora
│   ├── 04_funciones_busqueda.sql     10 búsquedas + procedimientos de diseñadora
│   ├── 05_procedimientos_importacion.sql   12 procedimientos de carga masiva
│   └── historico/                    Scripts de migración ya aplicados
│
├── HomeStaging_Estructura.sql        Estructura completa, sin registros
├── HomeStaging_Backup_Inserts.sql    Estructura + los 257 registros del proyecto
├── HomeStaging_Backup.sql            Versión antigua, con COPY
└── schema.sql                        Versión antigua de la estructura
```

### Qué script ejecutar

| Archivo | Cuándo usarlo |
|---|---|
| `HomeStaging_Estructura.sql` | El habitual. Monta toda la estructura sin registros; los datos se cargan después desde la aplicación. |
| `HomeStaging_Backup_Inserts.sql` | Igual que el anterior, pero con los 257 registros ya incluidos. |
| `HomeStaging_Backup.sql` | Versión antigua, con bloques `COPY`. Se conserva como historial. |
| `schema.sql` | Versión antigua de la estructura, anterior a los objetos nuevos. |
| `sql/historico/*` | No ejecutar. Migraciones ya absorbidas por los respaldos. Se conservan como historial. |

---

## El modelo

11 tablas · 9 claves foráneas · 17 tipos `ENUM` · 30+ procedimientos almacenados ·
13 triggers (10 de auditoría + 3 de negocio) · 1 proceso transaccional.

```
cliente ──< propiedad ──< proyecto ──< proyecto_servicio ──< articulo
                             │                  │                │
                             └──< pago          fotografo      proveedor
                                              (opcional)      (opcional)
```

El detalle está en [`docs/04_Modelo_Relacional.md`](docs/04_Modelo_Relacional.md), con el
diagrama entidad-relación y las cardinalidades.

### Proceso transaccional

El registro de un proyecto completo —cabecera, líneas de servicio y anticipo— se ejecuta
de forma atómica en
[`TransaccionDAO.registrarProyectoCompleto()`](src/main/java/org/example/Model/DAO/TransaccionDAO.java).
Si cualquiera de los tres pasos falla, no queda nada registrado.

---

## Problemas frecuentes

**`Filename too long` al clonar en Windows.** Ya no debería ocurrir, pero si aparece:

```bash
git clone -c core.longpaths=true https://github.com/becerrallan/ProyectoBaseDeDatos.git
```

**`la autentificación password falló para el usuario postgres`.** La contraseña de tu
PostgreSQL no es `admin`. Desde pgAdmin, en el Query Tool:

```sql
ALTER USER postgres WITH PASSWORD 'admin';
```

**`database "HomeStaging" does not exist`.** Falta crear la base. Ojo con las mayúsculas:
`HomeStaging`, no `homestaging`.
