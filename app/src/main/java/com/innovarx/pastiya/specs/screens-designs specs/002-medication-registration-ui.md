# PastiYa — UI de Registro de Medicamento

Guía de referencia para la implementación de la pantalla de alta (registro) de un medicamento, en base a las funcionalidades del MVP definidas en el documento de especificaciones (secciones 2.1 y 2.2).

---

## 1. Objetivo de la pantalla

Permitir que el usuario dé de alta un medicamento con toda la información necesaria para que PastiYa pueda generar sus notificaciones y llevar su historial de adherencia. Esta pantalla es el punto de entrada de datos más importante de la app: si el registro es tedioso o confuso, el usuario abandona antes de terminar, y sin un medicamento bien registrado no hay recordatorio ni historial posible.

**Por qué esto importa para el público objetivo:** dado que una parte importante de los usuarios son adultos mayores o personas con tratamientos múltiples, la pantalla debe priorizar claridad y avance por pasos por encima de la velocidad de captura. Es preferible un flujo un poco más largo pero que no genere errores, a un formulario denso donde se pueda omitir un campo crítico como el horario.

---

## 2. Estructura general: flujo por pasos (wizard)

Se propone dividir el registro en **pasos secuenciales** en lugar de un formulario largo de una sola pantalla.

| Paso | Contenido |
|---|---|
| **1. Datos del medicamento** | Nombre, forma, dosis, foto opcional |
| **2. Horario y frecuencia** | Tipo de patrón (fijo / irregular / PRN) y su configuración |
| **3. Notas y duración** (opcional) | Instrucciones especiales, fecha de inicio/fin del tratamiento |
| **4. Confirmación** | Resumen editable antes de guardar |

**Por qué un wizard y no un solo formulario:** reduce la carga cognitiva por pantalla (un problema conocido en formularios largos para adultos mayores), permite validar cada bloque de información antes de avanzar, y deja claro el progreso ("paso 2 de 4"), lo cual da al usuario una sensación de control sobre cuánto falta.

### Consideraciones de diseño transversales
- Indicador de progreso visible en la parte superior: una barra de 4 segmentos (los pasos completados y el actual en `primario-600`, los pendientes en `primario-100`) y debajo el texto "Paso N de 4 · nombre del paso", con "Siguiente: nombre del próximo paso" a la derecha ("Último paso" en el paso 4).
- Título de la pantalla "Agregar medicamento" en la barra superior, en todos los pasos.
- Cada paso abre con una pregunta o título grande y una línea de apoyo debajo (ver sección 2.1).
- Los campos obligatorios se marcan con un asterisco rojo (`rojo-700-texto`), con la leyenda "Los campos con * son obligatorios" bajo el título del paso 1. Los opcionales llevan "(opcional)" junto a la etiqueta.
- Cada bloque de campos va en su propia tarjeta (radio 16dp, elevación 1, `003-design.md` secciones 6 y 8).
- Dos controles de salida distintos, para que cada uno haga una sola cosa:
  - **"Cancelar" (✕), arriba a la izquierda, en todos los pasos:** sale del registro completo y siempre pide la confirmación de descarte de la sección 7.
  - **"Atrás", abajo junto a "Siguiente", desde el paso 2:** vuelve al paso anterior sin perder los datos ya ingresados. En el paso 1 no aparece, porque no hay paso anterior y haría lo mismo que "Cancelar"; ahí "Siguiente" ocupa todo el ancho.

  Referencias visuales de los cuatro pasos: `referencias/referencia-registro-paso1.png` a `referencia-registro-paso4.png`.

### 2.1 Textos de cada paso

Textos propuestos para el encabezado de cada paso. Como todo texto visible, van en `strings.xml`, nunca fijos en el código.

| Paso | Título | Línea de apoyo |
|---|---|---|
| 1 | "¿Qué medicamento vas a tomar?" | "Los campos con * son obligatorios." |
| 2 | "¿Cada cuánto lo tomas?" | "Elige el tipo de horario y configúralo." |
| 3 | "Notas y duración" | "Este paso es opcional." + enlace "Omitir este paso" |
| 4 | "Revisa y guarda" | "Toca "Editar" para corregir cualquier bloque." |

**Por qué una pregunta y no solo el nombre del paso:** una pregunta directa ("¿Qué medicamento vas a tomar?") le dice al usuario qué se espera de él en esa pantalla sin que tenga que interpretar una etiqueta técnica como "Datos del medicamento". El nombre técnico del paso se conserva en el indicador de progreso.
- Texto grande y alto contraste en todos los pasos, consistente con el requerimiento de accesibilidad (sección 3.3 de especificaciones).
- Botones de navegación ("Siguiente", "Atrás", "Guardar") con área táctil amplia (mínimo ~48dp).

---

## 3. Paso 1 — Datos del medicamento

### Campos
- **Nombre del medicamento** (texto libre, obligatorio)
- **Forma farmacéutica** (selector con íconos: pastilla, jarabe, inyección, gotas, otro)
- **Dosis** (campo numérico + unidad, dependiente de la forma elegida). Unidades que ofrece el selector; la primera es la que se propone por defecto:
  - Pastilla → tabletas, cápsulas, mg
  - Jarabe → ml
  - Inyección → ml, unidades
  - Gotas → gotas, ml
  - Otro → cualquier unidad ("otro" por defecto)

  El mapeo canónico (`MedicationForm → DoseUnit`) está en `004-database-design.md`, sección 5.2.
- **Foto del medicamento o su caja** (opcional; cámara o galería)

### Diseño de los controles
- **Forma:** cinco tarjetas en una fila, cada una con ícono **y** texto. La elegida se resalta con fondo `primario-100`, borde `primario-600` y una marca ✓ en la esquina.
- **Dosis:**
  - La cantidad se ajusta con botones grandes − / + a los lados del número, en lugar de un teclado numérico, para evitar errores de tipeo.
  - Junto al número se repite la unidad en palabras (ej. "cápsula por toma").
  - Debajo, en una fila propia, las unidades permitidas para la forma elegida, como chips con forma de cápsula. La elegida va en `primario-600` con texto blanco y ✓. Al cambiar la forma, se preselecciona la unidad por defecto de la nueva forma.
  - Texto de ayuda: "Las unidades cambian según la forma que elijas".
- **Foto:** un recuadro punteado con ícono de cámara, más dos botones: "Cámara" y "Galería". Cuando ya hay una foto, el recuadro la muestra en miniatura.
- **Navegación:** en el paso 1 solo aparece "Siguiente", a todo el ancho (sección 2).

**Por qué la dosis depende de la forma:** pedir "1 tableta" tiene sentido para una pastilla, pero no para un jarabe, donde la unidad natural es "ml". Adaptar la unidad según la forma evita que el usuario tenga que traducir mentalmente su medicamento a un formato genérico, y reduce errores de registro.

**Por qué la foto es opcional pero se ofrece aquí:** su propósito (según especificaciones 2.1) es identificación visual rápida, especialmente útil para adultos mayores que reconocen el empaque antes que el nombre. Ofrecerla en el primer paso, cuando el usuario ya tiene el medicamento a mano, es el momento de menor fricción para tomarla.

---

## 4. Paso 2 — Horario y frecuencia

Selector inicial de **tipo de patrón**, con tres opciones claramente diferenciadas:

### 4.1 Horario fijo
- Frecuencia por intervalo (ej. "cada 8 horas") o por veces al día con horas específicas (ej. "1 vez al día a las 9:00 am").
- Si es más de una toma al día, permitir capturar cada hora individualmente.

### 4.2 Patrón irregular
- Días alternos.
- Solo entre semana (lunes a viernes).
- N veces por semana (selección de días específicos en un mini-calendario semanal).

### 4.3 Según sea necesario (PRN)
- Sin horario fijo. En este caso no se configuran horas ni notificaciones automáticas de toma; el usuario registra manualmente cuando lo toma.
- Mostrar un mensaje breve aclarando esto (ej. "Este medicamento no tendrá recordatorios automáticos, pero podrás registrar cada toma cuando la tomes").
- Una toma PRN se registra directamente como "Tomado" en el momento en que el usuario la captura — nunca pasa por "Pendiente" ni puede vencer, porque no tiene una hora programada contra la cual medir el vencimiento (`004-database-design.md`, sección 3.6).

### 4.4 Diseño de los controles
- **Tipo de horario:** tres tarjetas tipo opción única (radio), una debajo de otra, cada una con ícono, nombre y una descripción corta:
  - "Horario fijo": "Todos los días, cada cierto tiempo o a horas exactas".
  - "Patrón irregular": "Días alternos, entre semana o días específicos".
  - "Según sea necesario": "Sin recordatorios; registras cada toma tú".
- **Debajo aparecen solo los controles del tipo elegido.** Para "Horario fijo":
  - Un selector de dos opciones: **"Cada cierto tiempo"** (por intervalo, `time_mode = INTERVAL`) y **"Horas exactas"** (`time_mode = SPECIFIC_TIMES`), en `004-database-design.md` sección 5.3.
  - Con "Cada cierto tiempo": "Cada N horas", con botones − / +, y "Primera toma", con selector de hora. Corresponden a `interval_hours` e `interval_start_minute`.
  - Con "Horas exactas": una fila por hora, con un botón para agregar otra hora.
- **Vista previa:** al final de la tarjeta, "Recibirás un recordatorio todos los días a las:" seguido de las horas resultantes como chips (ej. 7:00 am · 3:00 pm · 11:00 pm). En los patrones irregulares, la vista previa nombra también los días.

**Por qué una vista previa de las horas:** "cada 8 horas desde las 7:00" obliga a hacer una cuenta mental para saber si habrá un recordatorio de madrugada. Mostrar las horas resultantes antes de avanzar evita sorpresas y errores de configuración, que de otro modo solo se descubrirían al llegar la primera notificación a una hora inesperada.

**Por qué separar en tres modos en vez de un solo selector de "días y horas" genérico:** cada modo tiene una lógica de configuración distinta (intervalo vs. días específicos vs. sin horario), y mezclarlos en un único control terminaría confundiendo al usuario o forzando combinaciones que no aplican a todos los casos. Presentar el modo primero permite mostrar solo los controles relevantes a cada uno.

---

## 5. Paso 3 — Notas y duración (opcional)

- **Instrucciones especiales** (texto libre corto, ej. "tomar con alimentos", "no tomar con lácteos").
- **Fecha de inicio del tratamiento** (por defecto: hoy).
- **Fecha de fin** (opcional; útil para tratamientos con duración definida, ej. antibióticos).

### Diseño de los controles
- **"Omitir este paso"** es un enlace junto a la línea de apoyo del título. Lleva directo al paso 4 y deja la fecha de inicio en hoy, sin notas ni fecha de fin.
- **Instrucciones especiales:** un cuadro de texto de varias líneas, con ejemplos debajo como ayuda.
- **Fecha de inicio:** selector de fecha que muestra el día en palabras (ej. "Hoy, sábado 28 de noviembre").
- **Fecha de fin:** un interruptor "Tiene fecha de fin", con la aclaración "Útil para tratamientos con duración definida, como un antibiótico". Al activarlo aparece el selector de fecha, y debajo la duración calculada (ej. "Tratamiento de 7 días", contando el día de inicio y el de fin).

**Por qué un interruptor para la fecha de fin:** la mayoría de los tratamientos crónicos no tienen fecha de fin. Un interruptor apagado por defecto deja claro que el campo es opcional y evita que el usuario sienta que tiene que inventar una fecha.

**Por qué este paso es opcional y no obligatorio:** no toda la información aquí es indispensable para que el recordatorio funcione (a diferencia de nombre, forma, dosis y horario, que sí lo son). Marcarlo como paso opcional, con posibilidad de omitirlo directamente, evita que el usuario sienta que el registro es más largo de lo necesario.

---

## 6. Paso 4 — Confirmación

- Resumen de todo lo capturado: nombre, forma, dosis, foto (si hay), patrón de horario configurado, notas y duración.
- Cada bloque del resumen debe ser editable con un toque (regresa al paso correspondiente sin perder el resto de los datos).
- Botón principal **"Guardar medicamento"**, con ícono ✓, junto a "Atrás".

### Diseño del resumen
- Tres tarjetas, una por bloque: **Medicamento** (paso 1), **Horario** (paso 2) y **Notas y duración** (paso 3). Cada una lleva un botón "Editar" con ícono de lápiz en su esquina superior derecha.
- **Medicamento:** foto o, si no hay, el ícono de la forma con el texto "Sin foto"; nombre; forma y dosis (ej. "Pastilla · 1 cápsula por toma").
- **Horario:** tipo y frecuencia (ej. "Horario fijo · cada 8 horas"), los días, y las horas resultantes como chips, igual que la vista previa del paso 2.
- **Notas y duración:** las instrucciones y el rango de fechas con su duración (ej. "Del 28 de noviembre al 4 de diciembre (7 días)"). Si se omitió el paso 3, se muestra "Sin notas · Desde hoy, sin fecha de fin".

**Por qué una pantalla de confirmación:** al ser un registro con varios pasos, el usuario puede perder de vista lo que ya configuró. Un resumen final reduce errores de registro (ej. una hora mal capturada) antes de que el medicamento empiece a generar notificaciones.

---

## 7. Estados y validaciones

- No se puede avanzar del paso 1 sin nombre, forma y dosis.
- No se puede avanzar del paso 2 sin al menos un patrón de horario configurado (salvo PRN, que no requiere horas).
- Si el usuario intenta salir del flujo antes de guardar, mostrar confirmación de descarte ("¿Deseas salir sin guardar este medicamento?").

---

## 8. Fuera de alcance para esta pantalla

Estas funcionalidades pertenecen a otras pantallas o al plan Premium, y no deben aparecer en el registro básico:
- Control de inventario / cálculo de pastillas restantes (Premium, sección 3.1).
- Detección de interacciones medicamentosas (Premium, sección 3.1).
- Vinculación con perfiles de otros pacientes (modo cuidador, sección 3.2).

---

## 9. Pendiente de definir

- Si existirá un catálogo/autocompletado de nombres de medicamentos comunes, o si el registro es siempre 100% manual en el MVP.
- Qué pasa con las tomas de hoy cuya hora ya pasó cuando un medicamento se registra a media jornada (ej. se registra a las 9:41 con primera toma a las 7:00 am): si se crean como vencidas (`MISSED`), lo que bajaría la adherencia del día sin que el usuario haya fallado, o si la generación de tomas empieza en la siguiente hora futura. Mismo pendiente en `004-database-design.md`, sección 11.

Ya decididos, ver `004-medication-detail-edit-ui.md`: edición de un medicamento existente (vista única editable in situ, no el wizard de 4 pasos — sección 5); qué pasa con las notificaciones ya programadas al cambiar el horario (se cancelan y reprograman solo las tomas futuras pendientes — sección 6); archivar/desactivar sin eliminar, para conservar el historial (sección 7).
