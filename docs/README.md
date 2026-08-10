# Documentación y entregables

Índice de esta carpeta y su correspondencia con los entregables del enunciado.

---

## Entregables en PDF — `pdf/`

Los documentos que el enunciado pide **en formato PDF**:

| Archivo | Entregable | Contenido |
|---|---|---|
| [`pdf/Entregable_3_Modelo_Relacional.pdf`](pdf/Entregable_3_Modelo_Relacional.pdf) | **3** | Esquema relacional, diagrama entidad-relación, cardinalidades, integridad referencial y proceso transaccional |
| [`pdf/Entregable_6_Bitacora_de_Responsabilidades.pdf`](pdf/Entregable_6_Bitacora_de_Responsabilidades.pdf) | **6** | Responsabilidades por integrante, cronología y metodología de trabajo |
| [`pdf/Entregable_7_Documentacion_del_Proyecto.pdf`](pdf/Entregable_7_Documentacion_del_Proyecto.pdf) | **7** | a) descripción del modelo · b) normalización · c) diccionario de datos · d) capturas |
| [`pdf/Anexo_Triggers_y_Funciones.pdf`](pdf/Anexo_Triggers_y_Funciones.pdf) | *anexo* | Diagnóstico de los triggers existentes y diseño de los nuevos |

> **Pendiente:** la sección *d) Capturas de la aplicación* del entregable 7 está marcada
> en el propio PDF y hay que completarla antes de la entrega final. Ver más abajo cómo
> regenerar los PDF.

## Archivos de datos

| Archivo | Entregable | Contenido |
|---|---|---|
| [`Entregable_1_HomeStaging_NoNormalizado.xlsx`](Entregable_1_HomeStaging_NoNormalizado.xlsx) | **1** | Tabla plana: 76 columnas × 113 filas |
| [`Entregable_2_HomeStaging_Normalizado_3FN.xlsx`](Entregable_2_HomeStaging_Normalizado_3FN.xlsx) | **2** | 10 hojas, 257 registros — una por tabla del modelo |

Las diez hojas del archivo normalizado están además exportadas a CSV en
[`../datos/`](../datos/), que es lo que lee el módulo **Importar Datos** de la aplicación.

## Documentos fuente en Markdown

Los PDF se generan a partir de estos archivos. **Editar aquí, no el PDF.**

| Archivo | Va al entregable |
|---|---|
| [`01_Descripcion_y_Modelo_de_Negocio.md`](01_Descripcion_y_Modelo_de_Negocio.md) | 7a |
| [`02_Proceso_de_Normalizacion.md`](02_Proceso_de_Normalizacion.md) | 7b |
| [`03_Diccionario_de_Datos.md`](03_Diccionario_de_Datos.md) | 7c |
| [`04_Modelo_Relacional.md`](04_Modelo_Relacional.md) | 3 |
| [`05_Bitacora_de_Responsabilidades.md`](05_Bitacora_de_Responsabilidades.md) | 6 |
| [`06_Triggers_y_Funciones.md`](06_Triggers_y_Funciones.md) | Anexo |
| [`07_Pendientes_Tecnicos.md`](07_Pendientes_Tecnicos.md) | Control interno del equipo — no se entrega |

En GitHub, `04_Modelo_Relacional.md` muestra el diagrama entidad-relación renderizado
(bloque Mermaid). En el PDF ese diagrama aparece en su versión de texto, que es
equivalente.

---

## Cómo regenerar los PDF

Hacen falta **pandoc** y **Microsoft Edge**, ambos ya presentes en un Windows con pandoc
instalado. La conversión es `Markdown → HTML → PDF`:

```bash
pandoc 04_Modelo_Relacional.md -f gfm -t html5 --standalone \
       --css estilo_pdf.css --embed-resources -o salida.html

msedge --headless --disable-gpu --print-to-pdf-no-header \
       --print-to-pdf=pdf/Entregable_3_Modelo_Relacional.pdf salida.html
```

El entregable 7 concatena en un solo documento `01`, `02` y `03` más la sección de
capturas.

---

## Orden de lectura sugerido para la sustentación

```
  01 · ¿Qué negocio es y qué problema resuelve?
   ↓
  02 · ¿Cómo se llegó del Excel plano al modelo en 3FN?
   ↓
  04 · ¿Cómo quedó el modelo relacional y por qué?
   ↓
  03 · ¿Qué significa cada campo?
   ↓
  06 · ¿Qué lógica vive dentro del motor y por qué ahí?
   ↓
  05 · ¿Quién hizo qué?
```
