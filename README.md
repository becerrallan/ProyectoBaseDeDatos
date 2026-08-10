# Sistema de Gestión para Empresa de Home Staging

Proyecto final de **Base de Datos I** — Universidad de Especialidades Espíritu Santo.

Aplicación de escritorio en Java + JavaFX sobre PostgreSQL, para gestionar el servicio de
*home staging*: preparar y ambientar inmuebles para acelerar su venta o arriendo.

**Integrantes:** Allan Becerra · Bryan Grogan · Jeremy Llerena · Martin Lema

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

Desde la terminal:

```bash
createdb -U postgres HomeStaging
psql -U postgres -d HomeStaging -f HomeStaging_Backup_Inserts.sql
```

O desde pgAdmin: crear la base `HomeStaging`, abrir el Query Tool sobre ella y ejecutar el
contenido de `HomeStaging_Backup_Inserts.sql`.

Ese archivo es **autocontenido**: crea el esquema, los 18 tipos `ENUM`, las 11 tablas, los
procedimientos almacenados, las funciones, los 10 triggers de auditoría y carga los datos
de ejemplo. Empieza con `DROP SCHEMA public CASCADE`, así que se puede volver a ejecutar
para dejar la base como nueva.

### 2. Aplicar los objetos adicionales

```bash
psql -U postgres -d HomeStaging -f sql/03_correccion_auditoria.sql
psql -U postgres -d HomeStaging -f sql/01_triggers_negocio.sql
psql -U postgres -d HomeStaging -f sql/02_funciones_dashboard.sql
```

> Antes de aplicar `01_triggers_negocio.sql`, revisar el bloque **SANEAMIENTO PREVIO** que
> está al final de ese archivo. Los datos de ejemplo del backup incumplen algunas de las
> reglas nuevas, y conviene corregirlos primero.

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
├── docs/                  Documentación y entregables
│   ├── 01_Descripcion_y_Modelo_de_Negocio.md
│   ├── 02_Proceso_de_Normalizacion.md
│   ├── 03_Diccionario_de_Datos.md
│   ├── 04_Modelo_Relacional.md
│   ├── 05_Bitacora_de_Responsabilidades.md
│   ├── 06_Triggers_y_Funciones.md
│   ├── 07_Pendientes_Tecnicos.md
│   ├── Entregable_1_HomeStaging_NoNormalizado.xlsx
│   └── Entregable_2_HomeStaging_Normalizado_3FN.xlsx
│
├── sql/
│   ├── 01_triggers_negocio.sql       9 triggers de regla de negocio
│   ├── 02_funciones_dashboard.sql    5 indicadores + 7 reportes
│   ├── 03_correccion_auditoria.sql   Corrección del formato de la bitácora
│   └── historico/                    Scripts de migración ya aplicados
│
├── HomeStaging_Backup_Inserts.sql    Respaldo completo (estructura + datos)
├── HomeStaging_Backup.sql            Mismo respaldo, con COPY en vez de INSERT
└── schema.sql                        Solo estructura, sin datos
```

### Qué script ejecutar

| Archivo | Cuándo usarlo |
|---|---|
| `HomeStaging_Backup_Inserts.sql` | **El habitual.** Monta la base completa desde cero. |
| `HomeStaging_Backup.sql` | Equivalente, con bloques `COPY`. Más rápido en bases grandes. |
| `schema.sql` | Solo si se quiere la estructura sin ningún dato. |
| `sql/historico/*` | **No ejecutar.** Migraciones ya absorbidas por el respaldo. Se conservan como historial. |

---

## El modelo

11 tablas · 9 claves foráneas · 18 tipos `ENUM` · 30+ procedimientos almacenados ·
19 triggers · 1 proceso transaccional.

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
