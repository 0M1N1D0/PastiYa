# PastiYa — UI de Avance (pestaña "Avance")

Guía de referencia para la pestaña **Avance** de la barra de navegación (`007-navigation-ui.md`, sección 3). En la versión original de la referencia visual del Home (`referencias/referencia-homepage.png`), ya reemplazada, esta pestaña se llamaba "Reportes"; se renombró porque el reporte exportable en PDF es Premium y no existe en el MVP.

---

## 1. Objetivo de la pantalla

Responder "¿cómo voy en general con mi tratamiento?" con números simples. El Calendario (`003-adherence-history-ui.md`) responde "¿cómo me fue cada día?" y el Home (`001-home-page-ui.md`) responde "¿qué me toca ahora?".

**Qué es MVP y qué no:** el MVP muestra **números y resúmenes simples** calculados con los datos que ya existen en `dose_event`. Las **gráficas de tendencias** (`001-PastiYa_Especificaciones.md`, sección 3.5) y el **reporte exportable en PDF** (sección 3.1) siguen siendo Premium. Cuando se construyan, esta pestaña será su lugar natural. Hasta entonces, la pantalla no muestra avisos ni bloqueos de funciones Premium.

---

**Puntos de entrada:**
- La pestaña "Avance" de la barra de navegación.
- La tarjeta "Mi adherencia" del Home (`001-home-page-ui.md`, sección 4.1). Abre esta pestaña con el período "Semana" seleccionado, que es el que resume esa tarjeta.

---

## 2. Regla de cálculo de la adherencia

Todos los porcentajes de esta pantalla, el indicador de adherencia del Home (`001-home-page-ui.md`, sección 4.1) y la adherencia reciente del Detalle (`004-medication-detail-edit-ui.md`, sección 4) usan **la misma fórmula**:

> adherencia = tomas `TAKEN` ÷ tomas **resueltas** del período

- **Resueltas** = tomas programadas (`source = 'SCHEDULED'`) en estado `TAKEN`, `SKIPPED` o `MISSED`.
- Las tomas **vigentes** (aún pendientes o pospuestas sin vencer) y las **futuras** no cuentan todavía. Así, el porcentaje no baja solo porque el día no ha terminado: es el mismo criterio que el estado "En curso" del calendario (`004-database-design.md`, sección 3.6).
- Las tomas **PRN** no cuentan (`004-database-design.md`, sección 3.7).
- Una toma `MISSED` que el usuario confirma después pasa a `TAKEN` y **sí cuenta como tomada**.
- Si el período no tiene ninguna toma resuelta, se muestra "Sin datos" en vez de 0%.

**Por qué una sola fórmula:** si el Home dijera 75% y Avance dijera 80% para la misma semana, el usuario dejaría de confiar en ambos números.

---

## 3. Contenido

### 3.1 Selector de período
- Dos opciones fijas: **Semana** (por defecto, los últimos 7 días incluyendo hoy) y **Mes** (los últimos 30 días incluyendo hoy).
- Control segmentado grande, con área táctil de ~48dp.

**Por qué solo dos períodos y no un rango libre:** elegir fechas es una tarea difícil para parte del público objetivo. Dos opciones fijas cubren las dos preguntas habituales ("¿cómo voy esta semana?" y "¿cómo voy este mes?").

### 3.2 Adherencia general del período
- Porcentaje grande en un anillo de progreso (el mismo componente visual que el indicador del Home), calculado con la regla de la sección 2.
- Debajo, el dato en palabras: "Tomaste 21 de 28 tomas".
- Un mensaje breve de ánimo según el resultado (ej. "¡Vas muy bien!"). Debe ser siempre positivo o neutro, nunca culpabilizador, y **nunca una recomendación médica** (sección 5).

### 3.3 Racha
- "Racha actual: N días completos seguidos". Cuenta días consecutivos en estado **Completo** (`003-adherence-history-ui.md`, sección 4.2) hacia atrás desde ayer. Hoy suma a la racha solo si ya está Completo.
- Los días **Sin datos** no rompen la racha ni la aumentan; se saltan. Un día **Parcial** u **Omitido** la rompe. Un día **En curso** (hoy) no la rompe.
- Mejor racha histórica, como dato secundario.

### 3.4 Adherencia por medicamento
- Una fila por medicamento activo con al menos una toma resuelta en el período: foto o ícono, nombre y porcentaje del período con la misma fórmula.
- Orden: de menor a mayor adherencia, para que el medicamento que más se olvida quede arriba.
- Al tocar una fila se abre Detalle/Edición (`004-medication-detail-edit-ui.md`).
- Los medicamentos PRN no aparecen, porque no tienen tomas programadas contra las cuales medir.

### 3.5 Resumen de estados del período
- Conteo simple de tomas por estado: Tomadas / Omitidas / Vencidas sin registro, con el mismo ícono y color de cada estado (`003-design.md`, sección 3).

**Por qué números y no gráficas en el MVP:** un porcentaje y un conteo se leen de inmediato y se pueden leer en voz alta con TalkBack. Las gráficas son una función Premium con su propia especificación pendiente.

---

## 4. Estado vacío

Si el perfil no tiene ninguna toma programada resuelta todavía (usuario nuevo, o recién registró su primer medicamento):
- No se muestran porcentajes ni rachas en cero. En su lugar, un mensaje breve (ej. "Tu avance aparecerá aquí cuando registres tus primeras tomas").
- Si el perfil no tiene ningún medicamento, el mensaje lleva a la pestaña Medicamentos para agregar el primero, con una sola acción principal, como el resto de estados vacíos (`005-empty-state-onboarding-ui.md`, sección 5).

---

## 5. Consideraciones de diseño

- **Aviso médico:** esta pantalla informa el cumplimiento, no lo interpreta. Ningún mensaje sugiere cambiar dosis, horarios ni tratamientos (`001-PastiYa_Especificaciones.md`, sección 4). Ante una adherencia baja, el mensaje se limita a lo observado (ej. "Esta semana se registraron menos tomas"), sin consejo médico.
- Ícono + color en todo estado, nunca solo color (`003-design.md`, sección 3).
- Texto grande, alto contraste y modo adulto mayor (`003-design.md`, secciones 4.1, 5.1 y 5.2).
- Ningún texto fijo en el código: todo en `strings.xml`.
- Selector de perfil en la parte superior cuando el modo cuidador esté activo — `[Fase 2 · Premium]` (`007-navigation-ui.md`, sección 6).

---

## 6. Fuera de alcance para este documento

- Gráficas de tendencias por mes y por medicamento — Premium (`001-PastiYa_Especificaciones.md`, sección 3.5).
- Reporte exportable en PDF para el médico — Premium (sección 3.1). Cuando exista, su botón "Exportar" puede vivir en esta pantalla.
- Widgets y Wear OS — Premium (sección 3.5).

---

## 7. Pendiente de definir

- Si "Mes" debe ser el mes calendario en curso en lugar de los últimos 30 días. El encabezado del Calendario (`003-adherence-history-ui.md`, sección 4.3) usa el mes visible, así que ambos datos podrían no coincidir.
- Los textos exactos del mensaje de ánimo según rangos de adherencia.
