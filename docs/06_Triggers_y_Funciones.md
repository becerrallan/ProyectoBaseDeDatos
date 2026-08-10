# Triggers y Funciones: estado actual y ampliación propuesta

**Documento de investigación y diseño**
Scripts asociados: `sql/01_triggers_negocio.sql` · `sql/02_funciones_dashboard.sql`

---

## 1. Diagnóstico: qué hay hoy en la base

### 1.1 Triggers

La base tiene **10 triggers**, uno por cada tabla de negocio:

```
trg_cliente          trg_propiedad        trg_disenadora      trg_fotografo
trg_proveedor        trg_servicio         trg_proyecto        trg_proyecto_servicio
trg_articulo         trg_pago
```

Todos están definidos igual:

```sql
CREATE TRIGGER trg_<tabla>
    AFTER INSERT OR DELETE OR UPDATE ON public.<tabla>
    FOR EACH ROW EXECUTE FUNCTION public.registrar_cambio();
```

**Los diez ejecutan la misma función.** No son diez comportamientos distintos: son la
misma regla de auditoría replicada en diez tablas. Existe **una sola función de tipo
trigger** en toda la base (`registrar_cambio()`), y su cuerpo completo es un `INSERT`
sobre `control_cambio`.

> **Conclusión del diagnóstico:** la base **no tiene ningún trigger de regla de negocio**.
> La auditoría está bien resuelta y cumple el enunciado, pero toda la lógica que protege
> la coherencia de los datos —validaciones, cálculos derivados, sincronización de
> estados— está hoy fuera del motor: repartida entre la interfaz gráfica y el código
> Java, o simplemente ausente.

Esto importa porque una regla que solo vive en el formulario **no protege la base**:
cualquier `INSERT` ejecutado desde pgAdmin, desde un script o desde otra aplicación la
esquiva por completo.

### 1.2 Funciones

| Grupo | Cantidad | Detalle |
|---|---|---|
| Procedimientos CRUD | 30+ | `insertar_*`, `actualizar_*`, `eliminar_*` |
| Funciones de listado | 10 | `listar_*` |
| Indicadores del dashboard | 3 | `contar_clientes`, `contar_propiedades`, `contar_proyectos_en_progreso` |
| Reportes | 5 | `fn_reporte_balance_proyectos`, `fn_reporte_clientes_propiedades`, `fn_reporte_inventario_articulos`, `fn_reporte_rendimiento_disenadoras`, `fn_reporte_control_cambios` |

Los tres indicadores actuales son **conteos simples**: cuántos clientes, cuántas
propiedades, cuántos proyectos en curso. Son correctos, pero responden preguntas de
volumen, no de negocio. Ninguno dice si la empresa está ganando dinero, si va a cobrar lo
que le deben o si algún proyecto se está atrasando.

---

## 2. Criterio de selección

No se trata de agregar triggers para llegar a un número. Cada objeto propuesto debe
cumplir tres condiciones:

1. **Resolver un problema real del negocio**, no una hipótesis. Cada uno responde a una
   pregunta que la empresa se hace de verdad.
2. **Ser implementable con los datos que ya existen.** No se propone ningún trigger o
   función que requiera tablas o columnas nuevas.
3. **Estar en el lugar correcto.** Va al motor lo que debe cumplirse *siempre*, sin
   importar por dónde entre el dato. Lo que es solo comodidad de la interfaz se queda en
   la interfaz.

---

## 3. Triggers de negocio propuestos

> Script completo y ejecutable: `sql/01_triggers_negocio.sql`

### T1 · Recalcular el costo final del proyecto  ⭐ el más importante

**Objetos:** `trg_recalcular_costo_servicio`, `trg_recalcular_costo_articulo`
**Sobre:** `proyecto_servicio`, `articulo` — `AFTER INSERT OR UPDATE OR DELETE`

**El problema.** `proyecto.costo_final` es un dato **derivado**: el costo real de un
proyecto es la suma de sus servicios ejecutados más los artículos comprados o alquilados.
Hoy se teclea a mano. En los datos actualmente cargados hay proyectos en ejecución con
`costo_final = 0`, lo que hace que todo indicador financiero calculado sobre esa columna
—margen, desviación presupuestaria, saldo pendiente— sea falso.

**La solución.** Cada vez que cambia una línea de servicio o un artículo, el motor
recalcula el total del proyecto. El dato deja de depender de que alguien se acuerde de
actualizarlo.

**Valor.** Es la base de la que dependen T2 y casi todos los indicadores nuevos. Sin este
trigger, el resto se calcula sobre cifras que no significan nada.

### T2 · Impedir que un proyecto se cobre de más

**Objeto:** `trg_validar_pago_proyecto` · **Sobre:** `pago` — `BEFORE INSERT OR UPDATE`

**El problema.** Un proyecto se paga en varios abonos. Nada impide registrar abonos que
sumen más que el valor del proyecto: el cliente queda facturado por encima de lo
contratado.

**La solución.** Antes de aceptar un pago se suma lo ya abonado —sin contar los
anulados— y se compara contra el valor del proyecto. También se bloquean pagos sobre
proyectos cancelados. El mensaje de error indica el excedente exacto.

**Valor.** Protege la relación con el cliente y el cuadre contable. Es exactamente la
regla que se validó en el Taller 3 de la asignatura, aplicada al modelo del proyecto.

### T3 · Coherencia del cronograma

**Objeto:** `trg_validar_fechas_proyecto` · **Sobre:** `proyecto` — `BEFORE INSERT OR UPDATE`

**El problema.** Las cuatro fechas tienen un orden obligatorio
(`solicitud ≤ visita ≤ inicio ≤ fin`) que nada garantiza. Además hay estados que exigen
fechas: un proyecto `EN_EJECUCION` sin `fecha_inicio` hace imposible calcular su duración
o detectar que está atrasado.

**La solución.** Validar el orden de las fechas y la correspondencia entre estado y
fechas exigidas.

**Valor.** Sin esta regla, los indicadores de duración y atraso operan sobre datos
incompletos y devuelven cifras engañosas.

### T4 · El fotógrafo solo en servicios de fotografía

**Objeto:** `trg_validar_fotografo_servicio` · **Sobre:** `proyecto_servicio` — `BEFORE INSERT OR UPDATE`

**El problema.** `proyecto_servicio.fotografo_documento` admite cualquier fotógrafo en
cualquier línea. Se puede asignar un fotógrafo a un servicio de plomería. La clave
foránea garantiza que el fotógrafo *exista*, pero no que *tenga sentido ahí*.

**La solución.** Solo se acepta fotógrafo si el servicio es de categoría `Fotografía`.

**Valor.** Es el ejemplo más claro de una regla que una FK no puede expresar. Distorsiona
el costeo del servicio y la agenda del profesional.

### T5 · Sincronizar el estado de la propiedad

**Objeto:** `trg_sincronizar_estado_propiedad` · **Sobre:** `proyecto` — `AFTER INSERT OR UPDATE OF estado`

**El problema.** El estado de la propiedad se actualiza a mano y queda desfasado. Una
propiedad con un proyecto en ejecución **está** intervenida y no debería ofrecerse como
disponible.

**La solución.** El estado de la propiedad se deriva del estado del proyecto:
`EN_EJECUCION` → `En Remodelación`; `FINALIZADO` o `CANCELADO` → `Disponible`. Las
propiedades `Vendida` no se tocan: ese estado es terminal.

**Valor.** Convierte información que la empresa ya tiene en información utilizable, sin
pedirle nada extra al usuario.

### T6 · Trazabilidad de compras

**Objeto:** `trg_validar_articulo` · **Sobre:** `articulo` — `BEFORE INSERT OR UPDATE`

**El problema.** Un artículo `COMPRADO` o `ALQUILADO` representa una salida real de
dinero. Sin proveedor asociado no hay respaldo, no hay garantía que reclamar y el reporte
de compras por proveedor queda incompleto.

**La solución.** Exigir proveedor y precio unitario válido cuando el artículo pasa a un
estado que implica una transacción. Se valida además que la cantidad sea positiva.

**Valor.** Habilita el reporte de compras por proveedor y sostiene el cálculo de T1.

### T7 · Un proyecto cerrado no se modifica

**Objetos:** `trg_bloquear_servicio_cerrado`, `trg_bloquear_pago_cerrado`
**Sobre:** `proyecto_servicio`, `pago` — `BEFORE UPDATE OR DELETE`

**El problema.** Una vez facturado y cerrado un proyecto, sus servicios y pagos
pertenecen a un período contable. Modificarlos después cambia retroactivamente cifras ya
reportadas.

**La solución.** Bloquear la modificación y el borrado sobre proyectos `FINALIZADO` o
`CANCELADO`. Para corregir hay que reabrir el proyecto de forma explícita, y esa
reapertura queda registrada en `control_cambio`.

**Valor.** Es la regla de cierre contable. Junto con la bitácora de auditoría, es lo que
convierte al sistema en algo defendible ante una revisión.

### Resumen

| Trigger | Tabla | Momento | Regla |
|---|---|---|---|
| `trg_recalcular_costo_servicio` | `proyecto_servicio` | AFTER I/U/D | R9 |
| `trg_recalcular_costo_articulo` | `articulo` | AFTER I/U/D | R9 |
| `trg_validar_pago_proyecto` | `pago` | BEFORE I/U | R8 |
| `trg_validar_fechas_proyecto` | `proyecto` | BEFORE I/U | R10 |
| `trg_validar_fotografo_servicio` | `proyecto_servicio` | BEFORE I/U | R11 |
| `trg_sincronizar_estado_propiedad` | `proyecto` | AFTER I/U (estado) | R12 |
| `trg_validar_articulo` | `articulo` | BEFORE I/U | R13 |
| `trg_bloquear_servicio_cerrado` | `proyecto_servicio` | BEFORE U/D | R14 |
| `trg_bloquear_pago_cerrado` | `pago` | BEFORE U/D | R14 |

**Total tras la ampliación: 10 triggers de auditoría + 9 de negocio = 19 triggers**,
sobre 10 funciones de trigger distintas (frente a 1 actual).

### Cómo conviven con la auditoría

Los triggers nuevos **no reemplazan ni interfieren** con los diez de auditoría. Se
complementan por orden de ejecución de PostgreSQL:

```
   BEFORE  →  validaciones de negocio (T2, T3, T4, T6, T7)
              si alguna falla, la operación se aborta y no llega a escribirse
              ↓
   ESCRITURA de la fila
              ↓
   AFTER   →  auditoría (registrar_cambio) + efectos derivados (T1, T5)
```

Las actualizaciones que hacen T1 y T5 sobre `proyecto` y `propiedad` **también quedan
auditadas**, porque esas tablas tienen su propio trigger de auditoría. La bitácora
registrará así la cadena completa del efecto, que es justamente lo deseable.

No hay riesgo de recursión infinita: la función de auditoría solo escribe en
`control_cambio`, tabla que no tiene triggers.

---

## 4. Funciones propuestas para el dashboard

> Script completo y ejecutable: `sql/02_funciones_dashboard.sql`

### 4.1 Indicadores (tarjetas)

Se consumen desde Java igual que los tres actuales: `SELECT fn_kpi_xxx();`

| Función | Responde a | Por qué importa |
|---|---|---|
| `fn_kpi_ingresos_periodo(ini, fin)` | ¿Cuánto entró este mes? | La cifra de caja. Por defecto toma el mes en curso. |
| `fn_kpi_cartera_por_cobrar()` | ¿Cuánto me deben? | Decide si la empresa puede asumir proyectos nuevos o debe cobrar primero. |
| `fn_kpi_proyectos_atrasados()` | ¿Qué se está saliendo de plazo? | Un proyecto atrasado consume mobiliario alquilado y horas sin facturar. |
| `fn_kpi_ticket_promedio()` | ¿Cuánto factura un proyecto? | Base para cotizar y proyectar ingresos. |
| `fn_kpi_dias_promedio_ejecucion()` | ¿Cuánto tardamos realmente? | Permite comprometer plazos sobre datos y planificar la rotación del mobiliario. |

### 4.2 Reportes tabulares

Se consumen con `SELECT * FROM fn_reporte_xxx(...)`, exactamente el patrón que ya usa
`ReportesDAO`. **No requieren cambios en la capa de acceso a datos.**

| Función | Qué entrega | Decisión que habilita |
|---|---|---|
| `fn_reporte_servicios_mas_solicitados()` | Ranking de servicios, ingreso generado, y variación entre precio de catálogo y cobro real | Qué servicios potenciar y cuáles reajustar de precio |
| `fn_reporte_proyectos_atrasados()` | El detalle accionable: proyecto, cliente, diseñadora, días de atraso y saldo | A quién llamar hoy |
| `fn_reporte_cartera_clientes()` | Quién debe, cuánto y qué porcentaje lleva pagado | Priorización de cobranza |
| `fn_reporte_compras_proveedor()` | Volumen de compra cruzado con la calificación del proveedor | Con quién negociar precio; de quién depender menos |
| `fn_reporte_carga_disenadoras()` | Proyectos activos y valor en curso por diseñadora | A quién asignar el próximo proyecto sin saturarla |
| `fn_reporte_ingresos_mensuales(anio)` | Serie de 12 meses con recaudo y cierres | Estacionalidad; cuándo reforzar equipo |
| `fn_clasificar_cartera_cliente(doc)` | Proyectos del cliente clasificados en al día / parcial / sin pagos / vencido | Estado de un cliente antes de contactarlo |

### 4.3 Nota sobre el contenido de la asignatura

`fn_clasificar_cartera_cliente()` se implementó deliberadamente con un **ciclo `FOR` sobre
cursor implícito**, acumuladores, estructuras condicionales y `RETURN NEXT`, en lugar de
resolverse con una sola consulta agregada. Es la aplicación directa del contenido de
PL/pgSQL trabajado en los talleres de la asignatura (recorrido registro a registro).

Las demás funciones usan consultas agregadas por ser la forma correcta y eficiente de
resolver ese tipo de cálculo.

---

## 5. Orden de implementación recomendado

1. **Ejecutar el bloque de saneamiento** que está al final de
   `sql/01_triggers_negocio.sql`. Los datos actualmente cargados violan algunas reglas
   (hay proyectos `EN_EJECUCION` sin fecha de inicio); si se activan los triggers sin
   corregirlos, la aplicación fallará al editar esos registros.
2. Ejecutar `sql/01_triggers_negocio.sql` completo.
3. Ejecutar el `UPDATE` de recálculo masivo de `costo_final` que viene al final del mismo
   script, para que los proyectos existentes partan del valor correcto.
4. Ejecutar `sql/02_funciones_dashboard.sql`.
5. Verificar con las consultas de prueba incluidas al final de cada script.
6. Conectar los indicadores nuevos en `DashboardDAO` y los reportes nuevos en
   `ReportesDAO`, siguiendo el patrón que ya existe en esas clases.
7. Regenerar `HomeStaging_Backup.sql` para que el respaldo del repositorio incluya los
   objetos nuevos.

---

## 6. Evidencia para la sustentación

Casos de prueba sugeridos, uno por trigger, para documentar con captura:

| Trigger | Prueba que falla (rechazo esperado) | Prueba que pasa |
|---|---|---|
| T1 | — | Insertar un servicio y verificar que `proyecto.costo_final` cambió solo |
| T2 | Registrar un pago que supere el valor del proyecto | Registrar un abono dentro del saldo |
| T3 | Proyecto con `fecha_fin` anterior a `fecha_inicio` | Proyecto con fechas en orden |
| T4 | Asignar fotógrafo a un servicio de limpieza | Asignarlo a un servicio de fotografía |
| T5 | — | Pasar un proyecto a `EN_EJECUCION` y ver la propiedad en `En Remodelación` |
| T6 | Artículo `COMPRADO` sin proveedor | Artículo `COMPRADO` con proveedor y precio |
| T7 | Editar un pago de un proyecto `FINALIZADO` | Editarlo tras reabrir el proyecto |

Cada rechazo produce un mensaje explícito con los valores involucrados, lo que hace la
captura autoexplicativa.
