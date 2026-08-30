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
- Indicador de progreso visible en la parte superior (ej. puntos o barra "2 de 4").
- Botón "Atrás" siempre disponible, sin perder los datos ya ingresados.
- Texto grande y alto contraste en todos los pasos, consistente con el requerimiento de accesibilidad (sección 3.3 de especificaciones).
- Botones de navegación ("Siguiente", "Atrás", "Guardar") con área táctil amplia (mínimo ~48dp).

---

## 3. Paso 1 — Datos del medicamento

### Campos
- **Nombre del medicamento** (texto libre, obligatorio)
- **Forma farmacéutica** (selector con íconos: pastilla, jarabe, inyección, gotas, otro)
- **Dosis** (campo numérico + unidad, dependiente de la forma elegida — ej. "tabletas" si es pastilla, "ml" si es jarabe)
- **Foto del medicamento o su caja** (opcional; cámara o galería)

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

**Por qué separar en tres modos en vez de un solo selector de "días y horas" genérico:** cada modo tiene una lógica de configuración distinta (intervalo vs. días específicos vs. sin horario), y mezclarlos en un único control terminaría confundiendo al usuario o forzando combinaciones que no aplican a todos los casos. Presentar el modo primero permite mostrar solo los controles relevantes a cada uno.

---

## 5. Paso 3 — Notas y duración (opcional)

- **Instrucciones especiales** (texto libre corto, ej. "tomar con alimentos", "no tomar con lácteos").
- **Fecha de inicio del tratamiento** (por defecto: hoy).
- **Fecha de fin** (opcional; útil para tratamientos con duración definida, ej. antibióticos).

**Por qué este paso es opcional y no obligatorio:** no toda la información aquí es indispensable para que el recordatorio funcione (a diferencia de nombre, forma, dosis y horario, que sí lo son). Marcarlo como paso opcional, con posibilidad de omitirlo directamente, evita que el usuario sienta que el registro es más largo de lo necesario.

---

## 6. Paso 4 — Confirmación

- Resumen de todo lo capturado: nombre, forma, dosis, foto (si hay), patrón de horario configurado, notas y duración.
- Cada bloque del resumen debe ser editable con un toque (regresa al paso correspondiente sin perder el resto de los datos).
- Botón principal **"Guardar medicamento"**.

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

Ya decididos, ver `004-medication-detail-edit-ui.md`: edición de un medicamento existente (vista única editable in situ, no el wizard de 4 pasos — sección 5); qué pasa con las notificaciones ya programadas al cambiar el horario (se cancelan y reprograman solo las tomas futuras pendientes — sección 6); archivar/desactivar sin eliminar, para conservar el historial (sección 7).
