# Guía técnica del proyecto

Documento de estudio y referencia. Explica el sistema completo —arquitectura, base de
datos, objetos programados y decisiones de diseño—, anticipa las preguntas que pueden
hacerse en la sustentación y describe cómo introducir las modificaciones más habituales.

No es un entregable del enunciado: es material de trabajo del equipo.

---

## 1. Ficha técnica

| | |
|---|---|
| Dominio | Home staging: acondicionamiento de inmuebles para acelerar su venta o arriendo |
| Motor de base de datos | PostgreSQL 17 |
| Lenguaje | Java 21 |
| Interfaz | JavaFX 21 |
| Pool de conexiones | HikariCP 5.1 |
| Controlador JDBC | PostgreSQL 42.7.3 |
| Compilación | Maven 3.9 |
| Base de datos | `HomeStaging` en `localhost:5432` |
| Tablas | 11 (10 de negocio y 1 de auditoría) |
| Claves foráneas | 9 |
| Tipos enumerados | 17 |
| Procedimientos almacenados | 44 (30 de mantenimiento, 12 de carga masiva, 2 de diseñadora) |
| Funciones | 47 (11 de listado, 5 de reporte, 3 de conteo, 10 de búsqueda, 14 de panel, 4 de trigger) |
| Triggers | 13 (10 de auditoría, 3 de negocio) |
| Clases Java | 62 |
| Registros cargados | 257 en las 10 tablas de negocio |

---

## 2. El negocio, en dos minutos

Si preguntan de qué trata el proyecto, esta es la respuesta corta:

> Es un sistema para una empresa de *home staging*, que es el servicio de preparar un
> inmueble para venderlo o arrendarlo más rápido: limpieza, pintura, mobiliario de
> alquiler, decoración y fotografía profesional. La empresa opera en Ecuador. El sistema
> gestiona a los clientes, sus propiedades, los proyectos de intervención sobre cada
> propiedad, los servicios que se aplican, los artículos que se usan, los proveedores que
> los suministran y los pagos que hace el cliente.

La cadena central del negocio es:

```
cliente → propiedad → proyecto → línea de servicio → artículo
                          ↓
                        pago
```

Un cliente tiene una o varias propiedades. Sobre una propiedad se abre un proyecto. El
proyecto se compone de varias líneas de servicio (limpieza, pintura, ambientación,
fotografía). Cada línea puede consumir artículos, que vienen de un proveedor. Y el
proyecto recibe pagos: anticipo, abonos y saldo.

---

## 3. Arquitectura de la aplicación

### 3.1 Las capas

```
   ┌──────────────────────────────────────────────────────────┐
   │  Views (JavaFX)          Lo que ve el usuario            │
   │  ClienteView, ProyectoView, DashboardView, ...           │
   └───────────────────────────┬──────────────────────────────┘
                               │ llama a
   ┌───────────────────────────▼──────────────────────────────┐
   │  Controller              Coordina vista y datos          │
   │  ClienteController, TransaccionController, ...           │
   └───────────────────────────┬──────────────────────────────┘
                               │ llama a
   ┌───────────────────────────▼──────────────────────────────┐
   │  Model/DAO               Habla SQL con la base           │
   │  ClienteDAO, TransaccionDAO, ImportacionDAO, ...         │
   └───────────────────────────┬──────────────────────────────┘
                               │ pide conexión a
   ┌───────────────────────────▼──────────────────────────────┐
   │  Conexion/ConexionDB     Pool HikariCP                   │
   └───────────────────────────┬──────────────────────────────┘
                               │ JDBC
   ┌───────────────────────────▼──────────────────────────────┐
   │  PostgreSQL                                              │
   │  Tablas · Procedimientos · Funciones · Triggers          │
   └──────────────────────────────────────────────────────────┘

   Model/Entity: las 11 clases de datos (Cliente, Proyecto, ...) y los enums.
                 Viajan por todas las capas, no pertenecen a ninguna.
```

**Por qué esta separación.** Cada capa solo conoce a la de abajo. La vista no sabe SQL, el
DAO no sabe JavaFX. Si mañana se cambia la interfaz a web, los DAO se reutilizan sin tocar
una línea. Y si cambia el motor de base de datos, solo se toca la capa DAO.

### 3.2 Qué hay en cada paquete

| Paquete | Contiene | Ejemplo |
|---|---|---|
| `Conexion` | La única clase que abre conexiones | `ConexionDB` |
| `Model/Entity` | Clases de datos, un atributo por columna | `Cliente`, `Proyecto` |
| `Model/Entity/enums` | Los tipos cerrados, espejo de los `ENUM` de PostgreSQL | `EstadoProyecto`, `MetodoPago` |
| `Model/DAO` | Acceso a datos: una clase por tabla, más las especiales | `ClienteDAO`, `TransaccionDAO` |
| `Controller` | Intermediarios delgados entre vista y DAO | `ClienteController` |
| `Views` | Interfaz JavaFX | `ClienteView`, `MainLayout` |

### 3.3 Las clases especiales

Además de un DAO por tabla, hay cuatro que no siguen el patrón porque resuelven algo
distinto:

- **`TransaccionDAO`** — el proceso transaccional de registro de proyecto completo.
- **`ImportacionDAO`** — la carga masiva de archivos CSV.
- **`BusquedaDAO`** — las búsquedas de todos los módulos, delegadas a la base.
- **`ReportesDAO` y `DashboardDAO`** — consumen funciones de reporte e indicadores.

En las vistas hay dos piezas reutilizables que conviene conocer:

- **`GenericCrudView`** — plantilla de la pantalla de mantenimiento: tabla, paginación,
  búsqueda y botones. Las vistas concretas la extienden y solo aportan sus columnas y su
  formulario. Por eso las diez pantallas se ven y se comportan igual.
- **`UIValidationUtils`** — validación y formato en el formulario: restringe la escritura
  (solo enteros, solo letras, teléfono), valida correo, documento y URL, comprueba el orden
  de fechas, formatea moneda y fechas, y muestra los diálogos de aviso y confirmación.

### 3.4 `ConexionDB` y el pool

```java
config.setJdbcUrl("jdbc:postgresql://localhost:5432/HomeStaging");
config.setUsername("postgres");
config.setPassword("bgrogan");

String urlEntorno = System.getenv("DB_URL");         // si existe, tiene prioridad
String usuarioEntorno = System.getenv("DB_USER");
String claveEntorno = System.getenv("DB_PASSWORD");

config.setMaximumPoolSize(10);
config.setMinimumIdle(2);
```

Tres cosas que preguntar aquí son probables:

**¿Qué es un pool de conexiones y por qué HikariCP?** Abrir una conexión a PostgreSQL es
caro: hay negociación de red, autenticación y creación de un proceso en el servidor. Un
pool mantiene un conjunto de conexiones ya abiertas y las presta. Cuando el código llama a
`conn.close()`, la conexión no se cierra: vuelve al pool. Aquí el pool mantiene entre 2 y
10 conexiones.

**¿Por qué las credenciales están en el código?** Están como valor por defecto para que el
proyecto funcione al clonarlo, pero la clase lee primero las variables de entorno `DB_URL`,
`DB_USER` y `DB_PASSWORD`. En un despliegue real se usarían esas variables y el código no
llevaría contraseña alguna.

**Para ejecutarlo en otra máquina** hay dos opciones: definir las variables de entorno, o
igualar la contraseña local del usuario `postgres` a la que trae el código.

---

## 4. Recorrido completo de una operación

Conviene tener memorizado un recorrido de punta a punta. Ejemplo: **guardar un cliente
nuevo**.

1. El usuario llena el formulario en `ClienteView` y pulsa Guardar.
2. La vista valida con `UIValidationUtils`: que el documento sea numérico, que el correo
   tenga formato válido, que los obligatorios no estén vacíos. Si algo falla, muestra el
   aviso y no continúa.
3. La vista arma un objeto `Cliente` con los datos del formulario.
4. Llama a `clienteController.crearCliente(cliente)`.
5. El controlador delega en `clienteDAO.insertarCliente(cliente)`.
6. El DAO pide una conexión al pool y prepara la sentencia:
   ```java
   String sql = "CALL insertar_cliente(?,?, ?, ?, ?::tipo_cliente_enum, ?, ?, ?, ?, ?)";
   ```
7. Rellena los parámetros con `setString`, `setDate`, etc., y ejecuta.
8. En PostgreSQL, el procedimiento `insertar_cliente` hace el `INSERT` real.
9. El `INSERT` dispara el trigger `trg_cliente`, que ejecuta `registrar_cambio()` y escribe
   una fila en `control_cambio` con usuario, fecha, acción e identificación de la tabla.
10. El DAO cierra la conexión, que regresa al pool, y devuelve `true`.
11. La vista recarga la tabla y muestra el mensaje de éxito.

Ese recorrido es idéntico para las diez tablas. Lo único que cambia es el nombre del
procedimiento y los parámetros.

---

## 5. La base de datos

### 5.1 Las once tablas

Cinco son entidades independientes, es decir, no tienen ninguna clave foránea saliente y
pueden existir por sí solas:

- **`cliente`** — quien contrata. Clave primaria: `documento` (cédula, RUC o pasaporte).
- **`disenadora`** — la profesional que dirige el proyecto. Clave: `documento`.
- **`fotografo`** — recurso externo por sesión. Clave: `documento`.
- **`proveedor`** — quien suministra los artículos. Clave: `nit`, que en Ecuador es el RUC.
- **`servicio`** — catálogo de lo que la empresa ofrece, con su precio base.

Cuatro forman la cadena operativa:

- **`propiedad`** — el inmueble. Apunta a `cliente`.
- **`proyecto`** — el contrato de intervención. Apunta a `propiedad` y a `disenadora`.
- **`proyecto_servicio`** — la ejecución de un servicio dentro de un proyecto. Apunta a
  `proyecto`, a `servicio` y, opcionalmente, a `fotografo`.
- **`articulo`** — cada pieza usada. Apunta a `proyecto_servicio` y, opcionalmente, a
  `proveedor`.

Una es financiera:

- **`pago`** — cada abono del cliente. Apunta a `proyecto`. Clave: `numero_factura`.

Y una es de auditoría:

- **`control_cambio`** — la bitácora. Sin claves foráneas, deliberadamente.

### 5.2 La tabla asociativa, que es lo más preguntable

`proyecto_servicio` resuelve una relación muchos a muchos entre `proyecto` y `servicio`: un
proyecto aplica varios servicios, y un servicio se aplica en muchos proyectos.

Pero no es una simple tabla puente. Lleva atributos propios:

| Columna | Por qué está aquí y no en otra tabla |
|---|---|
| `costo` | El precio realmente cobrado depende del par proyecto-servicio, no solo del servicio |
| `fecha_ejecucion` | Es la fecha de *esa* ejecución concreta |
| `estado` | Esa línea puede estar pendiente mientras otras del mismo proyecto ya terminaron |
| `fotografo_documento` | El fotógrafo se asigna a la sesión fotográfica, no al proyecto entero |

El argumento con datos: en el archivo del proyecto, el servicio "Limpieza profunda" se
cobró entre 160 y 240 dólares según el inmueble, mientras su precio base de catálogo es
180. Si el costo viviera en `servicio`, no se podría representar esa variación; si viviera
en `proyecto`, no se sabría a qué servicio corresponde.

Por eso además tiene clave primaria propia, `id_proyecto_servicio`, en lugar de la clave
compuesta: así `articulo` puede referenciarla con una sola columna.

### 5.3 Estrategia de claves primarias

Se usó un criterio mixto y hay que saber justificarlo:

**Claves naturales** donde el negocio ya provee un identificador único y estable:
`cliente.documento`, `disenadora.documento`, `fotografo.documento`, `proveedor.nit`,
`proyecto.codigo`, `pago.numero_factura`. La cédula de una persona no cambia; el número de
una factura tampoco.

**Claves sustitutas** (`serial`, autoincremental) donde no existe ese identificador:
`propiedad.id_propiedad`, `servicio.id_servicio`, `proyecto_servicio.id_proyecto_servicio`,
`articulo.id_articulo`, `control_cambio.id_cambio`. La dirección de una propiedad no sirve
como clave: puede repetirse, puede corregirse y es larga.

### 5.4 Las nueve claves foráneas

| Tabla origen | Columna | Apunta a | Obligatoria |
|---|---|---|---|
| `propiedad` | `cliente_documento` | `cliente` | Sí |
| `proyecto` | `id_propiedad` | `propiedad` | Sí |
| `proyecto` | `disenadora_documento` | `disenadora` | Sí |
| `proyecto_servicio` | `proyecto_codigo` | `proyecto` | Sí |
| `proyecto_servicio` | `id_servicio` | `servicio` | Sí |
| `proyecto_servicio` | `fotografo_documento` | `fotografo` | No |
| `articulo` | `id_proyecto_servicio` | `proyecto_servicio` | Sí |
| `articulo` | `proveedor_nit` | `proveedor` | No |
| `pago` | `proyecto_codigo` | `proyecto` | Sí |

Las dos opcionales lo son por una razón de negocio: solo los servicios de fotografía llevan
fotógrafo, y un artículo todavía pendiente de compra aún no tiene proveedor asignado.

### 5.5 Los tipos enumerados

Hay 17 tipos `ENUM`. Su función es impedir que el mismo concepto se guarde de tres maneras
distintas ("Pagado", "PAGADO", "pagado"). Es control de dominio en el motor, no en la
aplicación.

Los más relevantes:

| Tipo | Valores |
|---|---|
| `estado_proyecto_enum` | SOLICITADO, EN_VISITA, EN_EJECUCION, FINALIZADO, CANCELADO |
| `estado_pago_enum` | PENDIENTE, PAGADO, ANULADO |
| `estado_propiedad_enum` | Disponible, Ocupada, En Remodelación, Vendida |
| `estado_proyecto_servicio_enum` | PENDIENTE, EN_PROGRESO, COMPLETADO, CANCELADO |
| `estado_compra_articulo_enum` | PENDIENTE, COMPRADO, ALQUILADO, DEVUELTO |
| `tipo_documento_enum` | CÉDULA, RUC, PASAPORTE |
| `tipo_cliente_enum` | Inmobiliaria, Particular, Propietario, Inversionista |
| `objetivo_propiedad_enum` | Venta, Arriendo, Airbnb, Vitrinismo |
| `prioridad_proyecto_enum` | BAJA, MEDIA, ALTA, URGENTE |
| `metodo_pago_enum` | Efectivo, Transferencia, Tarjeta Crédito, Tarjeta Débito, Cheque |
| `tipo_pago_enum` | Anticipo, Abono, Pago Total |
| `categoria_servicio_enum` | Diseño Interior, Fotografía, Limpieza, Pintura, Transporte, Jardinería, Plomería, Electricidad |

Cada uno tiene su clase espejo en `Model/Entity/enums`. Cuando el DAO envía un valor, lo
convierte explícitamente: `?::public.estado_proyecto_enum`. Sin esa conversión PostgreSQL
rechaza el parámetro, porque JDBC lo manda como texto.

---

## 6. Los objetos programados en la base

### 6.1 Procedimientos almacenados (30)

Tres por cada una de las diez tablas de negocio: `insertar_x`, `actualizar_x`,
`eliminar_x`. Todos siguen el mismo molde:

```sql
CREATE PROCEDURE public.insertar_cliente(
    IN p_documento character varying,
    IN p_tipo_documento public.tipo_documento_enum,
    ...
)
LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO public.cliente (documento, tipo_documento, ...)
    VALUES (p_documento, p_tipo_documento, ...);
END;
$$;
```

**Por qué procedimientos y no SQL en Java.** Es la pregunta más probable de toda la
sustentación. La respuesta: mantiene la lógica de datos dentro del motor, en un solo lugar
versionable y auditable; permite cambiar una regla sin recompilar la aplicación; cualquier
otro cliente que se conecte a la base usa las mismas reglas; y evita que las sentencias SQL
queden dispersas por el código.

**Diferencia entre función y procedimiento en PostgreSQL.** Un procedimiento se invoca con
`CALL`, no devuelve valor y puede controlar transacciones. Una función se invoca dentro de
un `SELECT`, devuelve un valor o una tabla y no puede hacer `COMMIT`. Por eso las altas y
bajas son procedimientos y las consultas son funciones.

### 6.2 Funciones de listado (11)

Una por tabla más `listar_control_cambios`. Devuelven todas las filas con
`RETURNS TABLE(...)` y `RETURN QUERY`. Es lo que alimenta las tablas de la interfaz.

### 6.3 Funciones de conteo (3)

`contar_clientes()`, `contar_propiedades()` y `contar_proyectos_en_progreso()`. Devuelven
un entero y alimentan las tarjetas del panel principal.

### 6.4 Funciones de reporte (5)

Son las del centro de reportes. Conviene saber qué calcula cada una:

| Función | Qué entrega |
|---|---|
| `fn_reporte_balance_proyectos` | Por proyecto: presupuesto, costo final, total recaudado, saldo pendiente y porcentaje de desviación respecto al presupuesto |
| `fn_reporte_clientes_propiedades` | Por cliente: cuántas propiedades tiene, su valor total y cuántos proyectos ha contratado |
| `fn_reporte_inventario_articulos` | Por categoría y ambiente: número de artículos, unidades, valor del inventario y precio promedio |
| `fn_reporte_rendimiento_disenadoras` | Por diseñadora y rango de fechas: proyectos totales, completados, promedio de días de ejecución y monto gestionado |
| `fn_reporte_control_cambios` | Las últimas N filas de la bitácora de auditoría |

### 6.5 Funciones del panel y adicionales (14)

En `sql/02_funciones_dashboard.sql`: cinco indicadores de valor único
(`fn_kpi_ingresos_periodo`, `fn_kpi_cartera_por_cobrar`, `fn_kpi_proyectos_atrasados`,
`fn_kpi_ticket_promedio`, `fn_kpi_dias_promedio_ejecucion`), siete reportes adicionales, y
dos que alimentan los gráficos del panel: `fn_dashboard_distribucion_clientes` y
`fn_dashboard_actividad_proyectos`.

Una merece mención aparte: **`fn_clasificar_cartera_cliente`** está escrita con un ciclo
`FOR` sobre cursor implícito, acumuladores y `RETURN NEXT`, en lugar de resolverse con una
consulta agregada. Es la aplicación directa del PL/pgSQL de los talleres de la asignatura,
y es la función que conviene mostrar si preguntan por manejo de cursores.

### 6.6 Los triggers de auditoría (10)

Diez triggers, uno por tabla de negocio, todos idénticos:

```sql
CREATE TRIGGER trg_cliente
    AFTER INSERT OR DELETE OR UPDATE ON public.cliente
    FOR EACH ROW EXECUTE FUNCTION public.registrar_cambio();
```

Y la función que ejecutan:

```sql
CREATE FUNCTION public.registrar_cambio() RETURNS trigger AS $$
BEGIN
    INSERT INTO control_cambio(usuario, fecha, accion, objeto)
    VALUES (current_user, NOW(), TG_OP, 'tabla ' || TG_TABLE_NAME);
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;
```

Hay que conocer las tres variables especiales: `TG_OP` es la operación (INSERT, UPDATE o
DELETE), `TG_TABLE_NAME` es la tabla que disparó el trigger y `current_user` es el usuario
de base de datos conectado.

**Por qué `AFTER` y no `BEFORE`.** Porque solo se quiere auditar lo que efectivamente
ocurrió. Si la operación falla por una restricción, el `AFTER` no llega a ejecutarse y no
se escribe una entrada falsa.

**Por qué `control_cambio` no tiene claves foráneas.** Porque una bitácora debe sobrevivir
al borrado de lo que audita. Si tuviera una clave foránea hacia `cliente`, borrar un cliente
obligaría a borrar su historial, que es justo lo contrario de auditar.

### 6.7 Los triggers de negocio (3)

Están en `sql/01_triggers_negocio.sql`. La justificación general: hay reglas que no se
pueden expresar con una restricción declarativa y que deben cumplirse aunque el dato entre
desde pgAdmin o desde un script, no solo desde el formulario.

**`trg_validar_fechas_proyecto`** — `BEFORE INSERT OR UPDATE` sobre `proyecto`. Exige que
haya fecha de solicitud y que el cronograma respete el orden solicitud ≤ visita ≤ inicio ≤
fin. Sin esto se registran proyectos que terminan antes de empezar, y los indicadores de
duración devuelven cifras sin sentido.

**`trg_recalcular_costo_proyecto`** — `AFTER INSERT OR UPDATE OR DELETE` sobre
`proyecto_servicio`. Recalcula `proyecto.costo_final` como la suma de los costos de sus
líneas de servicio. Es el más importante de los tres: `costo_final` es un dato derivado, y
mientras se tecleaba a mano quedaba desactualizado o en cero, lo que corrompía el balance,
el margen y la cartera. Si una línea cambia de proyecto, actualiza los dos proyectos
afectados.

**`trg_validar_pago_proyecto`** — `BEFORE INSERT OR UPDATE` sobre `pago`. Valida que la
fecha no sea futura, que el monto sea positivo, que el proyecto exista y que la suma de
abonos no supere el costo final del proyecto (o el presupuesto, mientras no haya costo
final). Evita facturar al cliente por encima de lo contratado.

**Orden de ejecución cuando se inserta un pago:**

```
   1. BEFORE  → trg_validar_pago_proyecto   (valida; si falla, aborta todo)
   2. Se escribe la fila
   3. AFTER   → trg_pago                    (registra en control_cambio)
```

---

## 7. El proceso transaccional

Es el requisito 5 del enunciado y está en `TransaccionDAO.registrarProyectoCompleto()`.

### 7.1 Qué hace

Registra en un solo acto atómico un proyecto completo: la cabecera, sus líneas de servicio
y el pago inicial.

```java
conn = ConexionDB.obtenerConexion();
conn.setAutoCommit(false);              // ← empieza la transacción

    psProyecto.executeUpdate();         // 1. INSERT en proyecto
    psServicio.executeBatch();          // 2. INSERT de N líneas de servicio
    psPago.executeUpdate();             // 3. INSERT del anticipo

conn.commit();                          // ← confirma las tres
return true;

catch (SQLException e) {
    conn.rollback();                    // ← revierte todo
    return false;
} finally {
    conn.setAutoCommit(true);
    conn.close();                       // devuelve la conexión al pool
}
```

### 7.2 Por qué debe ser atómico

| Si falla el paso… | …quedaría en la base |
|---|---|
| 2 (servicios) | Un proyecto sin servicios: un contrato vacío que no se puede facturar |
| 3 (pago) | Un contrato registrado sin el anticipo que lo confirma |
| 1 (proyecto) | Servicios y pagos huérfanos que violarían la integridad referencial |

### 7.3 Preguntas probables sobre esta parte

**¿Qué es `setAutoCommit(false)`?** Por defecto JDBC confirma cada sentencia por separado.
Al ponerlo en falso, las sentencias se acumulan hasta que se llame a `commit()` o
`rollback()`.

**¿Qué pasa si se cae la aplicación en medio?** La transacción nunca se confirma. PostgreSQL
la revierte cuando detecta que la conexión se perdió. La base queda consistente.

**¿Qué es `executeBatch()`?** Agrupa las N inserciones de líneas de servicio y las envía al
servidor en un solo viaje, en lugar de N viajes. Va dentro de la misma transacción.

**¿Por qué `setAutoCommit(true)` en el `finally`?** Porque la conexión vuelve al pool y será
reutilizada por otra operación. Si se devolviera con el autocommit desactivado, la siguiente
operación se comportaría de forma inesperada.

**¿Qué nivel de aislamiento usa?** El que trae PostgreSQL por defecto, *read committed*: la
transacción solo ve datos ya confirmados por otras transacciones.

---

## 8. El módulo de carga de archivos

Es el requisito 4 del enunciado. Está en `ImportacionDAO`, con su controlador y su vista.

### 8.1 Qué hace

Lee los diez archivos CSV de la carpeta `datos/` y guarda su contenido en la base. Los
archivos llevan prefijo numérico porque **ese es el orden de carga**, impuesto por las
claves foráneas: no se puede insertar una propiedad si su cliente no existe todavía.

```
01_cliente     02_propiedad    03_disenadora   04_fotografo   05_proveedor
06_servicio    07_proyecto     08_proyecto_servicio           09_articulo    10_pago
```

### 8.2 Decisiones de diseño que hay que saber defender

**Toda la lógica de inserción vive en la base**, en `sql/05_procedimientos_importacion.sql`.
Java se limita a leer el archivo, recorrer las filas y llamar:

```java
new Tabla("01_cliente.csv", "cliente", "CALL public.importar_cliente(?,?,?,?,?,?,?,?,?,?)"),
```

Es la misma convención del resto del proyecto. Los doce procedimientos son los diez
`importar_<tabla>` más `vaciar_tablas_negocio()` y `reajustar_secuencias()`.

**Usa procedimientos `importar_*` propios y no los `insertar_*` habituales.** El motivo:
esos generan los identificadores automáticamente, y en una carga masiva hay que conservar
los que vienen en los archivos, porque las claves foráneas entre archivos los referencian.
Si la base asignara otros, las relaciones se romperían.

**Cada procedimiento hace `ON CONFLICT ... DO UPDATE`.** Es un *upsert*: si el registro ya
existe lo actualiza en lugar de fallar, así que la carga se puede repetir sin vaciar.

**La conversión de tipos ocurre dentro del procedimiento**, con `NULLIF(p_x,'')::tipo`. La
aplicación manda todo como texto —que es como viene de un CSV— y no necesita conocer los
tipos de la base. La cadena vacía se traduce a nulo.

**Reajusta las secuencias al terminar**, con `CALL public.reajustar_secuencias()`. Sin esto,
la secuencia seguiría en 1 después de haber insertado identificadores hasta el 18, y el
primer alta desde la aplicación chocaría con una clave primaria existente. Es el error
clásico de este tipo de carga, y suele valorarse que esté resuelto.

**Lee el CSV con un analizador propio** de unas 40 líneas, que soporta comillas y comas
dentro del campo, en lugar de agregar una librería. Así `pom.xml` no suma dependencias.

**Todo va en una sola transacción**, con `rollback` ante cualquier fallo.

---

## 9. La normalización, resumida para defenderla

### 9.1 El punto de partida

Un archivo plano de 76 columnas y 113 filas, donde cada fila es un artículo dentro de una
línea de servicio de un proyecto, y arrastra repetidos los datos de cliente, propiedad,
proyecto, diseñadora, servicio, proveedor y fotógrafo.

La redundancia medida: la diseñadora Gabriela Andrade y sus 8 atributos aparecen en 31
filas; el cliente Constructora Puerta del Sol en 15; el proyecto PRJ-2026-004 en 9.

### 9.2 Las tres anomalías

- **Inserción**: no se puede dar de alta un proveedor nuevo hasta que exista una operación
  que lo use.
- **Actualización**: cambiar el teléfono de una diseñadora obliga a modificar 31 filas; si
  se actualizan 30, la información queda contradictoria.
- **Eliminación**: borrar la última línea de servicio de un proyecto se lleva por delante
  los datos del cliente y de la propiedad.

### 9.3 Las tres formas normales

**1FN** — atributos atómicos, sin grupos repetitivos y con clave primaria. Los campos ya
venían descompuestos (nombre y apellido separados), los servicios múltiples estaban en
filas y no en columnas, y se definió `id_registro` como clave.

**2FN** — eliminar dependencias parciales. La clave real es compuesta:
`{proyecto_codigo, servicio_nombre, articulo_nombre}`. Los datos del servicio dependen solo
de `servicio_nombre`, y los del proyecto solo de `proyecto_codigo`. De ahí salen `SERVICIO`,
`PROYECTO`, `PAGO` y la asociativa `PROYECTO_SERVICIO`.

**3FN** — eliminar dependencias transitivas. Dentro de `PROYECTO`, los datos del cliente
dependen de `cliente_documento`, que a su vez depende de la clave. De ahí salen `CLIENTE`,
`PROPIEDAD`, `DISENADORA`, `PROVEEDOR` y `FOTOGRAFO`.

### 9.4 Los atributos derivados eliminados

Si preguntan cómo se demuestra que está en 3FN, este es el mejor argumento concreto: se
eliminaron tres columnas calculables.

| Columna del archivo plano | Cómo se recalcula |
|---|---|
| `proyecto_duracion_dias` | `fecha_fin − fecha_inicio` |
| `articulo_subtotal` | `cantidad × precio_unitario` |
| `pago_total_proyecto` | Suma de los registros de `PAGO` del proyecto |

El tercero además habilitó algo que el archivo plano no permitía: representar varios pagos
por proyecto. Hay 36 pagos repartidos en 20 proyectos, con hasta tres abonos sobre un mismo
contrato.

### 9.5 El resultado

Diez tablas con 257 registros: cliente 15, propiedad 18, disenadora 5, fotografo 4,
proveedor 8, servicio 10, proyecto 21, proyecto_servicio 82, articulo 58, pago 36.

---

## 10. Preguntas probables y cómo responderlas

**¿En qué forma normal está el modelo y cómo lo demuestras?**
En tercera. Cada tabla tiene clave primaria, todos los atributos dependen de la clave
completa y ninguno depende de otro atributo no clave. La demostración concreta es que se
eliminaron los tres atributos derivados, y que ningún dato de una entidad se repite en otra:
el teléfono de la diseñadora existe una sola vez.

**¿Por qué no usaron una sola tabla de personas para clientes, diseñadoras y fotógrafos?**
Porque no comparten atributos ni comportamiento. El cliente tiene tipo de cliente y
dirección; la diseñadora, especialidad y tarifa por hora; el fotógrafo, tarifa por sesión y
portafolio. Unificarlas obligaría a dejar la mayoría de columnas nulas y a agregar un campo
discriminador, que es peor diseño.

**¿Por qué `control_cambio` no tiene claves foráneas?**
Porque debe sobrevivir al borrado de lo que audita. Con una clave foránea, borrar un cliente
obligaría a borrar su historial.

**¿Por qué un trigger y no una restricción `CHECK`?**
Un `CHECK` solo puede mirar columnas de la fila que se está insertando. Las reglas que
implementamos necesitan consultar otras tablas: la suma de pagos anteriores, o los costos de
las líneas de servicio. Eso un `CHECK` no lo puede hacer.

**¿Qué pasa si dos personas registran un pago al mismo tiempo?**
El trigger lee la suma de pagos y luego valida. Entre la lectura y la escritura hay una
ventana en la que otra transacción podría insertar otro pago, y ambos podrían pasar la
validación. Es una condición de carrera conocida. Se resolvería bloqueando la fila del
proyecto con `SELECT ... FOR UPDATE` antes de sumar. Con un solo usuario no se manifiesta.

**¿Cómo evitan la inyección SQL?**
Con `PreparedStatement` en todos los casos: los valores viajan como parámetros y nunca se
concatenan en la cadena SQL.

**¿Qué es `RETURNS TABLE` y en qué se diferencia de devolver un cursor?**
`RETURNS TABLE` define la estructura de las filas que devuelve la función, y se consulta con
`SELECT * FROM funcion()` como si fuera una tabla. Es más simple que devolver un
`refcursor`, que obliga al cliente a abrirlo y recorrerlo.

**¿Dónde usan cursores?**
En `fn_clasificar_cartera_cliente`, con un ciclo `FOR ... IN SELECT`, que es un cursor
implícito: PostgreSQL abre el cursor, recorre las filas y lo cierra automáticamente.

**¿Qué gana el negocio con este sistema?**
Saber cuánto cuesta realmente cada proyecto frente a lo presupuestado, cuánto le deben,
qué proyectos están atrasados, qué servicios se venden más y qué carga tiene cada
diseñadora. Antes eso estaba en una hoja de cálculo donde el mismo dato se repetía decenas
de veces.

**¿Por qué JavaFX y no una aplicación web?**
Es una aplicación interna para el personal de la empresa, que trabaja desde equipos fijos.
Una aplicación de escritorio evita montar un servidor y simplifica el despliegue. La
arquitectura en capas permitiría cambiar solo la capa de vista si más adelante se quisiera
migrar a web.

---

## 11. Cómo hacer las modificaciones más habituales

### 11.1 Agregar una columna a una tabla existente

Ejemplo: agregar `observaciones` a `cliente`.

1. En la base: `ALTER TABLE cliente ADD COLUMN observaciones text;`
2. Actualizar los procedimientos `insertar_cliente` y `actualizar_cliente` para que reciban
   el parámetro nuevo, y `listar_clientes` para que lo devuelva.
3. En `Model/Entity/Cliente.java`: agregar el atributo con su *getter* y *setter*.
4. En `ClienteDAO`: agregar el parámetro en las llamadas `CALL` y leerlo en el `ResultSet`.
5. En `ClienteView`: agregar el campo al formulario y la columna a la tabla.
6. Regenerar el respaldo.

El orden importa: primero la base, luego la entidad, luego el DAO, luego la vista.

### 11.2 Agregar una tabla nueva

1. Crear la tabla con su clave primaria y sus claves foráneas.
2. Crear los tres procedimientos y la función de listado, copiando el molde de una tabla
   existente.
3. Crear el trigger de auditoría apuntando a `registrar_cambio()`.
4. Crear la entidad en `Model/Entity` y, si tiene dominios cerrados, sus enums.
5. Crear el DAO copiando uno existente.
6. Crear el controlador, que es una clase de veinte líneas.
7. Crear la vista extendiendo `GenericCrudView`.
8. Registrar la vista en `MainLayout`: una línea en `addNavButton` y otra en `setupViews`.

### 11.3 Agregar un reporte

1. Escribir la función en PostgreSQL con `RETURNS TABLE(...)` y `RETURN QUERY`.
2. En `ReportesDAO`, agregar un método que ejecute `SELECT * FROM fn_nombre()` y declare los
   títulos de las columnas.
3. En `ReportesView`, agregar la opción al desplegable y el caso correspondiente.

No hace falta tocar nada más: la vista construye la tabla dinámicamente a partir del
resultado.

### 11.4 Agregar un trigger

1. Escribir la función con `RETURNS trigger`, terminando en `RETURN NEW` para los `BEFORE` y
   `RETURN NULL` para los `AFTER`.
2. Crear el trigger indicando tabla, momento y operaciones.
3. Antes de activarlo, comprobar que los datos ya cargados no incumplan la nueva regla: si
   la incumplen, la aplicación fallará al editarlos.
4. Documentarlo en el anexo y agregarlo al script versionado.

### 11.5 Cambiar la conexión a la base

Definir las variables de entorno `DB_URL`, `DB_USER` y `DB_PASSWORD`. Tienen prioridad sobre
los valores del código. No hace falta recompilar.

---

## 12. Puntos débiles conocidos

Conviene tenerlos identificados: si los señalan, es mejor reconocerlos con la solución en la
mano que ser tomado por sorpresa.

**El costo del proyecto nunca baja.** `fn_recalcular_costo_proyecto` usa
`GREATEST(costo_final_actual, suma_de_servicios)`, de modo que funciona como marca de agua:
sube cuando los servicios suman más, pero no corrige a la baja. Si se elimina una línea de
servicio o se le reduce el costo, `proyecto.costo_final` conserva el valor anterior. Es una
decisión deliberada para no perder el costo cargado desde los archivos, que incluye también
los artículos; pero conviene tenerlo presente si preguntan qué pasa al eliminar un servicio.

**Los montos no tienen decimales.** Todas las columnas monetarias son `numeric(15,0)` o
`numeric(12,0)`. Con datos en dólares se pierden los centavos. La corrección es migrar a
`numeric(12,2)`.

**Falta una restricción de unicidad en `proyecto_servicio`.** No existe
`UNIQUE (proyecto_codigo, id_servicio)`, así que puede agregarse dos veces el mismo servicio
al mismo proyecto. Si el negocio no lo permite, hay que agregarla; si lo permite —por
ejemplo, dos jornadas de limpieza en fechas distintas— conviene dejarlo documentado.

**Las claves foráneas no declaran acción referencial.** Todas quedan en `NO ACTION`. Borrar
un cliente con propiedades devuelve un error crudo de PostgreSQL a la interfaz, en lugar de
un mensaje comprensible. Se resuelve capturando `foreign_key_violation` en los
procedimientos `eliminar_*`.

**Condición de carrera en la validación de pagos**, descrita en la sección 10.

**Nombres heredados del conjunto de datos original.** `proveedor.nit` contiene en realidad
el RUC, y `propiedad.estrato` usa una escala de estratificación que no corresponde al
contexto ecuatoriano. Están documentados en el diccionario de datos.

---

## 13. Rutas y comandos útiles

```
ProyectoBaseDeDatos/
├── src/main/java/org/example/
│   ├── Conexion/ConexionDB.java              Pool de conexiones
│   ├── Model/Entity/                         11 entidades + enums
│   ├── Model/DAO/                            Acceso a datos
│   ├── Controller/                           Controladores
│   └── Views/                                Interfaz JavaFX
├── datos/                                    Los 10 CSV que carga la aplicación
├── docs/                                     Documentación y entregables
├── sql/                                      Triggers y funciones adicionales
├── HomeStaging_Backup_Inserts.sql            Respaldo completo
└── pom.xml
```

Puesta en marcha:

```bash
createdb -U postgres HomeStaging
psql -U postgres -d HomeStaging -f HomeStaging_Backup_Inserts.sql
psql -U postgres -d HomeStaging -f sql/03_correccion_auditoria.sql
psql -U postgres -d HomeStaging -f sql/01_triggers_negocio.sql
psql -U postgres -d HomeStaging -f sql/02_funciones_dashboard.sql
mvn javafx:run
```

Consultas de comprobación rápidas:

```sql
-- Cuántos registros hay por tabla
SELECT 'cliente' t, COUNT(*) FROM cliente
UNION ALL SELECT 'proyecto', COUNT(*) FROM proyecto
UNION ALL SELECT 'pago', COUNT(*) FROM pago;

-- Los triggers activos
SELECT tgname, relname FROM pg_trigger t
JOIN pg_class c ON c.oid = t.tgrelid
WHERE NOT tgisinternal ORDER BY relname;

-- Las últimas entradas de la bitácora
SELECT * FROM control_cambio ORDER BY id_cambio DESC LIMIT 10;

-- Comprobar que costo_final cuadra con sus servicios
SELECT p.codigo, p.costo_final, SUM(ps.costo) AS suma_servicios
FROM proyecto p JOIN proyecto_servicio ps ON ps.proyecto_codigo = p.codigo
GROUP BY p.codigo, p.costo_final;
```
