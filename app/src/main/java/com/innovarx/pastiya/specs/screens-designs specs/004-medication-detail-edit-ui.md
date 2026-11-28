# PastiYa — UI de Detalle y Edición de Medicamento

Guía de referencia para la implementación de la pantalla de detalle/edición de un medicamento ya registrado. Esta pantalla no aparece de forma explícita en el documento de especificaciones ni en el de Registro, pero ambos la dan por hecha: el Home necesita un lugar al que llevar al usuario cuando toca un medicamento de su lista, y el documento de Registro deja abierta la pregunta de "qué pasa al editar" (sección 9).

---

## 1. Objetivo de la pantalla

Mostrar toda la información de un medicamento ya registrado, y permitir modificarla o darlo de baja, sin obligar al usuario a repetir el proceso de alta completo. Es la contraparte natural de la pantalla de Registro: mientras esa resuelve "cómo doy de alta un medicamento", esta resuelve "cómo lo reviso, corrijo o retiro".

**Por qué es una pantalla distinta al Registro y no el mismo flujo reutilizado:** al registrar, el usuario no tiene nada que revisar todavía, así que el flujo de pasos (wizard) tiene sentido para ir construyendo la información desde cero. Al editar, en cambio, el usuario ya conoce sus datos y normalmente solo quiere corregir un campo puntual (ej. cambiar la hora de una toma). Forzarlo a recorrer 4 pasos para cambiar un solo dato sería más fricción de la necesaria.

---

## 2. Punto de entrada

- Se accede al tocar un medicamento desde:
  - La tarjeta de "Próxima toma" en el Home (documento de Home, sección 3).
  - La lista de medicamentos tomados en el Home (documento de Home, sección 4.2).
  - El detalle de un día en la vista de Historial de adherencia (documento de Historial, sección 5).
  - La lista de la pestaña **Medicamentos** (`009-medications-list-ui.md`), que es el punto de entrada principal para modificar un medicamento, incluidos los archivados.
  - El resumen por medicamento de la pestaña **Avance** (`010-progress-ui.md`, sección 3.4).

---

## 3. Estructura general de la pantalla

A diferencia del Registro (wizard de pasos), esta pantalla se presenta como una **vista única de solo lectura**, con la opción de entrar a modo edición.

| Modo | Comportamiento |
|---|---|
| **Vista (por defecto)** | Muestra todos los datos del medicamento, no editables |
| **Edición** | Los mismos campos se vuelven editables in situ, agrupados por bloque |

**Por qué una vista única y no otro wizard:** el usuario llega aquí para consultar algo puntual con más frecuencia de la que llega para editar. Mostrar todo de un vistazo, en modo lectura, sirve mejor a ese caso de uso principal (consulta) sin obligar a navegar pasos innecesarios. La edición se activa solo cuando el usuario explícitamente la pide.

---

## 4. Contenido en modo Vista

- **Foto del medicamento** (o ícono genérico según forma, igual que en el Home).
- **Nombre del medicamento**
- **Forma y dosis** (ej. "Pastilla — 1 tableta")
- **Patrón de horario** configurado (fijo, irregular o PRN), descrito en lenguaje simple (ej. "Cada 8 horas" o "Lunes, miércoles y viernes a las 9:00 am")
- **Notas** (instrucciones especiales, si se registraron)
- **Duración del tratamiento** (fecha de inicio, y fecha de fin si aplica)
- **Adherencia reciente de este medicamento en particular** (ej. "Tomaste 12 de 14 tomas en los últimos 7 días"), calculada con la misma regla que la pestaña Avance (`010-progress-ui.md`, sección 2)

**Por qué incluir la adherencia reciente aquí y no solo en el Historial general:** el Historial (documento aparte) muestra la adherencia agregada de todos los medicamentos por día; esta pantalla es el lugar donde el usuario evalúa un medicamento específico, así que mostrar su propia racha en contexto responde directamente a la pregunta "¿cómo voy con este medicamento en particular?", sin que el usuario tenga que ir a buscarlo en otra pantalla.

### Acciones disponibles desde la vista
- Botón **"Editar"**
- Botón **"Eliminar / Archivar medicamento"**

---

## 5. Modo edición

Al tocar "Editar", los mismos bloques de información se vuelven editables directamente sobre la misma pantalla (no un wizard nuevo). **Todo dato capturado en el Registro puede corregirse aquí, sin excepción** — no hay un campo del medicamento que quede fuera de la edición una vez creado:

- Nombre, forma, dosis, foto — editables como campos individuales.
- Patrón de horario — al tocarlo, se abre el mismo selector de configuración usado en el Registro (fijo / irregular / PRN), reutilizando ese componente en vez de duplicarlo.
- Notas y duración (fecha de inicio y fecha de fin) — editables directamente.

Botones **"Guardar cambios"** y **"Cancelar"** fijos en la parte inferior mientras se está en modo edición.

**Por qué reutilizar el componente de horario del Registro:** la configuración de un patrón de horario es la parte más compleja del formulario (ver documento de Registro, sección 4); construir un segundo componente para el mismo propósito duplicaría lógica y crearía el riesgo de que ambos flujos terminen comportándose distinto ante los mismos datos.

**Por qué no advertir cambios campo por campo:** los cambios solo se aplican al tocar "Guardar cambios"; si el usuario cancela, se descartan. Esto evita ediciones accidentales a medio terminar.

### 5.1 Lo que no es editable: las fechas de auditoría y el perfil dueño

El **perfil** al que pertenece el medicamento tampoco es un dato del formulario. No se captura en el Registro (el medicamento se crea en el perfil activo) y no se puede cambiar después (`004-database-design.md`, sección 5.2). Si se registró en el perfil equivocado, se elimina y se vuelve a registrar (sección 7).

**Fecha de creación** y **fecha de última modificación** son metadatos internos que la app fija sola (`created_at` / `updated_at`, `004-database-design.md` sección 3.3) — no aparecen como campos en el formulario de edición, y ninguna acción del usuario puede alterarlos. "Fecha de inicio del tratamiento" y "fecha de fin" (sección 3, Registro) sí son datos del usuario y sí son editables; no deben confundirse con estas dos.

**Por qué justo estas dos quedan fuera:** son el rastro de auditoría que distingue "un dato tal como se capturó originalmente" de "un dato que fue corregido después" — si el propio usuario pudiera moverlas, perderían ese valor como referencia confiable, tanto para depuración como para una futura sincronización por última-escritura-gana.

---

## 6. Cambios que afectan notificaciones u horarios

Si el usuario modifica el patrón de horario de un medicamento activo, se debe advertir con claridad que esto afecta las notificaciones futuras:

- Mensaje de confirmación al guardar (ej. "Esto actualizará los recordatorios de este medicamento a partir de ahora").

Lo que cambia y lo que no, al guardar cualquier edición:

- **La hora y el estado de una toma ya ocurrida no cambian.** Una toma ya confirmada, omitida, pospuesta o vencida sin registro conserva la hora con la que fue registrada y su estado, sin importar qué se edite después en el medicamento.
- **El nombre, forma, dosis y notas que se muestran en el historial son siempre los actuales del medicamento.** Si el usuario corrige un dato mal capturado (ej. el nombre), la corrección se refleja de inmediato en todas las tomas del historial, pasadas y futuras — no se guarda una copia del dato "tal como estaba" en cada toma.
- **Solo se regeneran las tomas futuras aún pendientes** (y sus recordatorios) cuando cambia el patrón de horario o las fechas de tratamiento; las tomas ya actuadas y las pasadas no se recalculan.

**Por qué esta combinación y no "todo congelado" ni "todo vivo":** congelar también nombre/dosis dejaría rastro de datos incorrectos en el historial cada vez que el usuario corrige un error de captura, que es justamente el caso que se quiere resolver sin fricción. Pero congelar la hora y el estado de lo ya ocurrido es igual de necesario: si el usuario tomaba un medicamento cada 8 horas y luego cambia a cada 12, las tomas ya confirmadas bajo el patrón anterior siguen siendo un registro histórico válido de lo que pasó, y alterarlas retroactivamente distorsionaría la adherencia real reflejada en el Historial. Ver el mecanismo completo en `004-database-design.md`, secciones 3.2–3.4.

---

## 7. Eliminar o archivar

Al tocar "Eliminar / Archivar medicamento", presentar dos opciones diferenciadas, no una sola acción destructiva:

- **Archivar**: el medicamento deja de generar notificaciones y desaparece de la lista activa, pero su historial de tomas pasadas se conserva íntegro.
- **Eliminar definitivamente**: borra el medicamento, su horario y **todo su historial de tomas asociado**, sin excepción — con una confirmación explícita adicional dado que es una acción irreversible.

**Por qué separar archivar de eliminar:** un tratamiento que termina (ej. un antibiótico de 10 días) no significa que el usuario o su médico quieran perder ese historial; archivar cubre el caso más común (tratamiento terminado) sin arriesgar datos. Eliminar, en cambio, existe para el caso en que el registro nunca debió existir — el usuario se equivocó al darlo de alta (nombre incorrecto, medicamento duplicado, registro de prueba) y quiere poder deshacerlo por completo, historial incluido, sin dejar un rastro ilegible. Por eso eliminar no puede ser parcial: un historial huérfano (sin el nombre/dosis del medicamento que ya no existe) no tendría cómo mostrarse en el calendario.

---

## 8. Fuera de alcance para esta pantalla

- Lista general de "Mis medicamentos" — especificada en su propio documento, `009-medications-list-ui.md` (pestaña Medicamentos).
- Control de inventario / recompra — Premium, sección 3.1 de especificaciones.
- Detección de interacciones con otros medicamentos registrados — Premium, sección 3.1.

---

## 9. Pendiente de definir

- Si "Archivar" permite reactivar el medicamento después, y cómo se retoma su horario al hacerlo.
- Comportamiento cuando el medicamento eliminado pertenece a un perfil gestionado en modo cuidador (sección 3.2 de especificaciones): ¿requiere alguna confirmación o notificación adicional al paciente vinculado?
- ~~Si existe una pantalla de listado "Mis medicamentos" en el MVP~~ — **Resuelto (2026-11-28):** sí, es la pestaña Medicamentos (`009-medications-list-ui.md`, `007-navigation-ui.md` sección 3).
