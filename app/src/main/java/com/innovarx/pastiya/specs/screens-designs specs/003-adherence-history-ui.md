# PastiYa — UI de Historial de Adherencia (Calendario)

> En la barra de navegación esta pantalla corresponde a la pestaña **"Calendario"** (`007-navigation-ui.md`, sección 3).

Guía de referencia para la implementación de la pantalla de historial de adherencia, funcionalidad indispensable del MVP (sección 2.5 de especificaciones) y explícitamente excluida del Home (secciones 4.1 y 6 del documento de Home).

---

## 1. Objetivo de la pantalla

Dar al usuario y a su cuidador una vista completa, día por día, de qué tan bien se ha seguido el tratamiento — a diferencia del Home, que solo muestra el resumen del día actual y una lista corta de tomas recientes. Esta pantalla es la respuesta a la pregunta "¿cómo he estado en general?", no "¿qué me toca ahora?".

**Por qué es una pantalla separada y no parte del Home:** el propio documento de Home ya establece esta separación de forma intencional — el detalle día por día "no debe mostrar el detalle día por día aquí" porque competiría visualmente con la tarjeta de próxima toma, que es la acción más crítica del día. Mantener el historial en una pantalla propia permite que el usuario profundice cuando quiera, sin que esa información compita por espacio con la acción inmediata.

---

## 2. Punto de entrada

- Acceso directo desde la pestaña **"Calendario"** de la barra de navegación inferior (`007-navigation-ui.md`, sección 3).
- El indicador "Mi adherencia" del Home **no** lleva a esta pantalla sino a la pestaña Avance (`001-home-page-ui.md`, sección 4.1), porque ambos muestran porcentajes y esta pantalla muestra estado por día.

---

## 3. Estructura general de la pantalla

| Zona | Contenido |
|---|---|
| **Encabezado** | Navegación entre meses (o semanas) + resumen numérico del período visible |
| **Calendario** | Cuadrícula mensual con indicador visual por día |
| **Detalle del día** | Lista de tomas del día seleccionado, con estado |

---

## 4. Vista de calendario

### 4.1 Formato
- Vista **mensual** por defecto, con navegación hacia mes anterior / siguiente.
- Cada celda representa un día e incluye un indicador visual de estado.

### 4.2 Estados por día
- **Completo**: todas las tomas programadas del día fueron confirmadas como "Tomado". Las tomas PRN no cuentan como "programadas" y no entran en este cálculo (`004-database-design.md`, sección 3.7); un día con solo un PRN tomado y ningún medicamento programado cae en "Sin datos".
- **Parcial**: al menos una toma confirmada y al menos una omitida, vencida sin registro, o pospuesta.
- **En curso**: es el día de hoy y todavía hay al menos una toma **vigente** — su hora aún no pasa, o pasó hace menos de un minuto, o está pospuesta y su nuevo aviso todavía no llega. Una vez que ya no queda ninguna toma vigente (todas fueron confirmadas, omitidas o vencieron), el día toma de inmediato su estado final (Completo / Parcial / Omitido), sin esperar a que cambie el día.
- **Omitido**: ninguna toma del día fue confirmada, y ya no queda ninguna vigente (o el día ya pasó).
- **Sin datos / futuro**: días futuros o sin medicamentos programados, sin indicador de estado.

Cada estado se representa con **ícono + color**, no solo color, siguiendo el mismo criterio de accesibilidad para daltonismo que ya se definió para la lista de tomas del Home (sección 4.2 del documento de Home).

**Por qué cinco estados y no tres:** la especificación (2.5) enumera "completo, parcial, omitido", pero esos tres no alcanzan a cubrir el día de hoy — con todas sus tomas todavía sin responder, ninguna regla de "completo" ni de "omitido" aplica limpiamente, y clasificarlo como Omitido acusaría de incumplimiento un día que apenas está en curso. **En curso** cubre ese hueco; el día de hoy deja de ser un caso especial de "futuro" para tener su propio estado. La regla exacta de vigencia y vencimiento (1 minuto de gracia tras la hora programada, o tras el nuevo aviso de una pospuesta) vive en `004-database-design.md`, sección 3.6.

### 4.3 Resumen del período visible
- En el encabezado, un dato agregado simple del mes visible (ej. "22 de 27 días completos") para dar contexto general antes de entrar al detalle de un día específico.
- El denominador cuenta solo los días del mes que ya tienen un estado final (Completo, Parcial u Omitido). No cuenta los días Sin datos, los futuros ni el día de hoy mientras esté En curso, para que el dato no baje solo porque el mes no ha terminado.

### 4.4 Diseño

Referencia visual: `referencias/referencia-calendario.png`.

- **Título** "Calendario" arriba, igual que el nombre de la pestaña.
- **Encabezado del mes:** el nombre del mes y el año al centro, con el resumen de la sección 4.3 debajo. A los lados, botones circulares grandes (~44dp) con flechas para ir al mes anterior y al siguiente.
- **La semana empieza en lunes** (L M M J V S D), como es habitual en los calendarios en español.
- **Cada celda** muestra el número del día y, debajo, el ícono de su estado con los colores de `003-design.md` sección 3.1: ✓ menta (Completo), ◐ ámbar (Parcial), ⏳ azul primario con borde (En curso), ✕ rojo (Omitido). Los días Sin datos y futuros solo muestran el número, en gris.
- **Hoy** se marca con un borde `primario-500` y el número en negrita azul.
- **Día seleccionado:** fondo `primario-100` y borde `primario-600`. Al abrir la pestaña, el día seleccionado es hoy.
- **Leyenda** debajo de la cuadrícula con los cuatro estados (ícono + nombre). Así el usuario no tiene que memorizar qué significa cada ícono.

---

## 5. Detalle del día seleccionado

Al tocar un día en el calendario, se despliega debajo (o en una hoja inferior/bottom sheet) el detalle de ese día:

- Nombre del medicamento
- Hora programada
- Estado (tomado / omitido / pospuesto / vencida sin registro), con el mismo ícono + color usado en el Home

El nombre, forma y dosis mostrados son siempre los **actuales** del medicamento (si el usuario los corrigió después de que la toma ocurriera, la fila refleja la corrección); la hora y el estado, en cambio, son los que quedaron registrados al momento de la toma y no cambian (`004-medication-detail-edit-ui.md`, sección 6; `004-database-design.md`, sección 3.2).

**Por qué reutilizar el mismo formato de fila que la lista del Home:** el usuario ya reconoce ese patrón visual (nombre + hora + estado) de la pantalla principal; repetirlo aquí reduce la curva de aprendizaje en vez de introducir un formato nuevo para el mismo tipo de dato.

- Si el día no tiene medicamentos programados, mostrar un mensaje simple (ej. "No había medicamentos programados este día") en vez de dejar el espacio vacío.

**Diseño del detalle:**
- Se despliega **debajo** del calendario, en una tarjeta, en lugar de una hoja inferior. Así el usuario ve el día elegido y su detalle al mismo tiempo.
- Encabezado con:
  - la fecha en palabras (ej. "Viernes 27 de noviembre");
  - el dato del día (ej. "Tomaste 6 de 8 tomas"), que cuenta solo las tomas programadas, igual que el estado del día (`004-database-design.md`, sección 3.7);
  - a la derecha, un chip con el estado del día y su ícono.
- Filas con el mismo formato que la lista del Home (`001-home-page-ui.md`, sección 4.2): miniatura, nombre y dosis, hora, chip de estado y chevron hacia Detalle/Edición. Van en orden cronológico. Las tomas PRN también aparecen, aunque no cuenten en el dato del día.
- El estado "omitida (vencida)" usa la etiqueta corta **"Vencida"** con su ícono ⊘, para distinguirla de "Omitido" (✕), que es el usuario pulsando el botón (`003-design.md`, sección 3).

---

## 6. Modo cuidador (si el perfil es de cuidador) — `[Fase 2 · Premium]`

`001-PastiYa_Especificaciones.md` (sección 3.2) clasifica el modo cuidador como Premium. Esta sección se especifica en detalle desde ahora, junto con el resto de la pantalla, para que el diseño del calendario no tenga que rediseñarse cuando el modo cuidador se active — pero no se construye en el MVP.

- Si el usuario administra **perfiles múltiples** (sección 3.2 de especificaciones), esta pantalla debe mostrar un **selector de paciente** en la parte superior, antes del calendario.
- El calendario y el detalle del día se filtran siempre por el perfil seleccionado; no se mezclan datos de distintos pacientes en una misma vista.

**Por qué un selector explícito y no una vista combinada:** mezclar el estado de adherencia de varios pacientes en un mismo calendario haría ambigua la lectura de cada día (¿de quién es ese "parcial"?). Un selector simple mantiene la vista igual de clara que para un usuario con un solo perfil, solo que con un paso previo de selección.

---

## 7. Fuera de alcance para esta pantalla

- **Gráficas de tendencias** (por mes, por medicamento) — Premium, sección 3.5. Esta pantalla muestra estado diario, no tendencias agregadas en gráfica.
- **Reporte exportable en PDF para el médico** — Premium, sección 3.1. Cuando exista, su botón "Exportar" vivirá en la pestaña Avance (`010-progress-ui.md`, sección 6), no en esta pantalla.
- **Porcentajes de adherencia, rachas y adherencia por medicamento** — MVP, pero en la pestaña Avance (`010-progress-ui.md`). Esta pantalla se limita al estado de cada día y al dato agregado del mes visible (sección 4.3).
- **Alertas de interacciones medicamentosas** — Premium, sección 3.1.
- **Control de inventario** — Premium, sección 3.1.

---

## 8. Pendiente de definir

- Si además de la vista mensual se ofrecerá una vista semanal, y bajo qué criterio se elige una u otra por defecto.
- ~~Si el estado "Pospuesto" cuenta como parcial o se distingue visualmente de "Omitido" a nivel de día completo~~ — **Resuelto:** mientras la(s) toma(s) pospuesta(s) siguen vigentes, el día es **En curso**; al vencer su nuevo aviso (1 minuto de gracia) pasan a `MISSED` y, si no hay ninguna `TAKEN` ese día, el día se pinta Omitido (`004-database-design.md`, secciones 3.6 y 8).
- ~~Punto exacto de entrada al flujo de exportación PDF (Premium) desde esta pantalla~~ — **Resuelto:** el botón "Exportar" vivirá en la pestaña Avance, no aquí (sección 7; `010-progress-ui.md`, sección 6).
- Ya decidido (ver sección 5): editar un medicamento actualiza de inmediato el nombre/dosis mostrado en todo su historial; eliminarlo hace que sus tomas desaparezcan del calendario, por el borrado en cascada definido en `004-database-design.md` (secciones 3.2 y 3.5).
