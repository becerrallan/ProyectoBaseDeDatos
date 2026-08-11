# Bitácora del trabajo realizado

Proyecto: Sistema de Gestión para Empresa de Home Staging
Asignatura: Base de Datos I — UEES
Repositorio: https://github.com/becerrallan/ProyectoBaseDeDatos

---

## 1. Organización del equipo

El grupo se organizó en dos frentes de trabajo que avanzaron en paralelo: la capa de
aplicación, escrita en Java con JavaFX, y la capa de datos, sobre PostgreSQL. Cada frente
quedó a cargo de dos integrantes, con reuniones de avance para sincronizar los puntos en
que ambas capas se tocan, que fueron principalmente la definición de los tipos enumerados
y la firma de los procedimientos almacenados.

| Integrante | Frente | Responsabilidad principal |
|---|---|---|
| Allan Becerra | Aplicación | Arquitectura y capa de acceso a datos |
| Martin Lema | Aplicación | Interfaz gráfica, validaciones y experiencia de uso |
| Bryan Grogan | Base de datos | Modelo relacional, DDL y programación almacenada |
| Jeremy Llerena | Base de datos | Fuente de datos, normalización, auditoría y documentación |

## 2. Detalle por integrante

### Allan Becerra

Definió la arquitectura en capas del sistema, con la separación entre vistas,
controladores, objetos de acceso a datos y capa de conexión, siguiendo el patrón
modelo-vista-controlador con una capa DAO independiente. Implementó `ConexionDB` sobre un
pool de conexiones HikariCP, de modo que la aplicación no abra y cierre una conexión por
cada operación.

Construyó las once clases de entidad y los tipos enumerados del lado Java, en
correspondencia uno a uno con los tipos `ENUM` definidos en PostgreSQL, y los objetos de
acceso a datos, resolviendo las operaciones mediante llamadas a procedimientos almacenados
en lugar de SQL embebido. Implementó también el proceso transaccional de registro de
proyecto completo, con control explícito de confirmación y reversión, y los controladores
que median entre las vistas y la capa de datos. Se encargó del panel de indicadores y de la
gestión del repositorio: ramas, solicitudes de incorporación de cambios e integración de
los aportes del equipo.

### Martin Lema

Construyó las vistas de mantenimiento de la aplicación, incluida la vista genérica
reutilizable que estandariza el comportamiento de las tablas y el componente de acciones
por fila. Diseñó la disposición general de la ventana y la navegación entre módulos.

Implementó la validación y el saneamiento de los datos en el formulario, antes de que
lleguen a la base, cubriendo formatos de documento, correo electrónico, teléfono, campos
numéricos y fechas, así como la normalización de provincias y ciudades del país. Desarrolló
la vista del proceso transaccional, que captura en un solo formulario la cabecera del
proyecto, sus líneas de servicio y el anticipo, y la vista del centro de reportes. Completó
la presentación tabular con paginación y con el formateo de valores monetarios y de fechas,
además de la hoja de estilos de la aplicación.

### Bryan Grogan

Diseñó el modelo relacional en tercera forma normal: la definición de las once tablas, la
elección de las claves primarias bajo un criterio mixto entre claves naturales y
sustitutas, y las nueve claves foráneas que sostienen la integridad referencial. Escribió
el lenguaje de definición de datos completo, con sus restricciones de no nulidad, valores
por defecto y verificación.

Definió los tipos `ENUM` para el control de los dominios cerrados y programó los
procedimientos almacenados de inserción, actualización y eliminación de las diez tablas de
negocio, junto con las funciones de listado. Ejecutó la migración de las columnas de tipo
`varchar` a tipos enumerados, con la actualización de todos los procedimientos y funciones
afectados. Implementó además las funciones de búsqueda y el cursor explícito, y mantiene el
respaldo completo de la base.

### Jeremy Llerena

Construyó el archivo de origen no normalizado, diseñado deliberadamente con redundancia y
dependencias para que el ejercicio de normalización tuviera material real sobre el cual
trabajar. Ejecutó el proceso de normalización de la primera a la tercera forma normal, con
la identificación de la clave candidata compuesta, la detección de las dependencias
parciales y transitivas y la eliminación de los atributos derivados, y generó el archivo de
datos normalizado junto con su exportación a los archivos que carga la aplicación.

Diseñó la tabla `control_cambio` y la función de disparador que la alimenta, con los diez
triggers que registran toda operación de escritura sobre las tablas de negocio. Programó
las funciones de reporte que consume el módulo correspondiente y las funciones de indicador
del panel principal. Se encargó de la documentación del proyecto: la descripción del modelo
de negocio, la memoria del proceso de normalización, el diccionario de datos, el modelo
relacional y esta bitácora.

## 3. Cronología

| Fecha | Hito |
|---|---|
| 13 de julio | Estructura inicial del proyecto y definición de la arquitectura en capas |
| 15 de julio | Primeras entidades y objetos de acceso a datos |
| 20 de julio | Modelo de datos completo del lado de la aplicación |
| 22 de julio | Capa de datos y controladores cerrados |
| 2 de agosto | Módulos de mantenimiento implementados y saneamiento de datos en formulario |
| 7 de agosto | Interfaz gráfica completa; mejoras de validación, formato y paginación |
| 8 de agosto | Tipos enumerados en ambas capas, funcionalidad del panel y regeneración del respaldo |
| 9 de agosto | Carga masiva de archivos, triggers de negocio, funciones de búsqueda y documentación |

## 4. Metodología de trabajo

El equipo trabajó de forma presencial y coordinada, con reuniones de avance y reparto de
tareas por frente. El intercambio de archivos —guiones SQL, respaldos de la base, hojas de
cálculo y capturas de prueba— se realizó de manera directa entre los integrantes, y la
consolidación en el repositorio se hizo de forma centralizada por quien tenía configurado
el entorno de integración.

Conviene dejar constancia de que, por esa razón, el historial de confirmaciones del
repositorio no refleja de manera proporcional la participación de cada integrante. Los
aportes correspondientes al diseño del modelo y a la capa de datos se incorporaron a través
de las confirmaciones de integración y no como confirmaciones individuales. El reparto de
responsabilidades declarado en las secciones anteriores es el que corresponde al trabajo
efectivamente realizado.

En cuanto al control de versiones, se trabajó sobre un repositorio alojado en GitHub con
rama principal `master`, empleando ramas de trabajo para los desarrollos de mayor alcance
—el rediseño de la interfaz y el cierre de documentación y carga de datos— que se
integraron mediante solicitudes de incorporación de cambios.

## 5. Estado de los entregables

| Entregable | Responsable | Estado |
|---|---|---|
| 1. Archivo de origen no normalizado | Jeremy Llerena | Completado |
| 2. Archivos derivados de la normalización | Jeremy Llerena | Completado |
| 3. Modelo relacional | Bryan Grogan y Jeremy Llerena | Completado |
| 4. Código fuente de la aplicación | Allan Becerra y Martin Lema | Completado |
| 5. Script de la base de datos con los datos | Bryan Grogan | Por regenerar tras la carga |
| 6. Bitácora de responsabilidades | Jeremy Llerena | Este documento |
| 7. Documento de descripción, normalización, diccionario y capturas | Jeremy Llerena | Pendiente la sección de capturas |
