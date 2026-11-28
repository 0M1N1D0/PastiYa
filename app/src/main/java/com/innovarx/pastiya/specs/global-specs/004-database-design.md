# PastiYa — Diseño de Base de Datos (Room)

Modelo de datos local para la app, implementado con **Room** sobre SQLite. Resuelve el pendiente abierto en `001-PastiYa_Especificaciones.md` (sección 6, "Diseñar el modelo de base de datos") y en `002-arquitectura.md` (sección 9.1), a partir de lo que exigen los ocho documentos de `screens designs specs/` y de los principios de arquitectura ya definidos (offline-first, Clean Architecture, *package by feature*).

---

## 1. Propósito y alcance

Este documento define **todas las tablas necesarias para el MVP**, más las tablas **Premium** que ya se pueden anticipar a partir de la sección 3 de especificaciones, marcadas explícitamente como **Fase 2**. Incluirlas ahora, aunque no se implementen todavía, evita migraciones de Room disruptivas cuando esas funciones se activen — el esquema crece agregando tablas nuevas, no reestructurando las existentes.

**Se deriva de:**
- `001-PastiYa_Especificaciones.md` — MVP (sección 2) y funciones Premium (sección 3).
- `002-arquitectura.md` — Room como fuente de verdad offline-first, estructura *package by feature*, backend solo para modo cuidador.
- `001-home-page-ui.md`, `002-medication-registration-ui.md`, `003-adherence-history-ui.md`, `004-medication-detail-edit-ui.md`, `005-empty-state-onboarding-ui.md`, `006-settings-ui.md`, `007-navigation-ui.md`, `008-onboarding-ui.md` — qué dato necesita cada pantalla.

**Fuera de alcance:** el esquema de la API REST (FastAPI) del backend de sincronización, que corresponde a un documento de arquitectura de backend aparte; aquí solo se definen los campos locales que soportan esa sincronización (sección 7).

---

## 2. Principios de diseño del esquema

- **Offline-first:** Room es la fuente de verdad. Ninguna pantalla del MVP depende de red; el backend (cuando exista, modo cuidador) sincroniza *sobre* estos datos, nunca los reemplaza (`002-arquitectura.md`, sección 6).
- **Una entidad Room por feature:** siguiendo *package by feature* (`002-arquitectura.md`, sección 7.1), cada `@Entity` vive en `feature_x/data/local/` junto a su DAO; la instancia de `RoomDatabase` se define una sola vez en `core/database/`.
- **Las entidades no cruzan a `domain/`:** cada entidad Room se mapea a un modelo de dominio propio en el repositorio (`data/repository/`); el `ViewModel` y los casos de uso nunca importan una clase anotada con `@Entity`. Esto es lo que permite, según `002-arquitectura.md` sección 8, que el dominio no dependa de Room.
- **Enums como texto, no como ordinal:** todo campo de tipo enumerado se persiste como `TEXT` (vía `TypeConverter`), nunca como el índice entero del enum — un reordenamiento futuro del enum en Kotlin no debe corromper datos ya guardados.
- **Claves foráneas explícitas con `onDelete`:** cada relación declara su comportamiento de borrado en Room (`CASCADE`, `SET_NULL`), coherente con las reglas de negocio de cada pantalla (ver sección 3).

---

## 3. Decisiones clave y su justificación

### 3.1 Tomas materializadas (`dose_event`)

En vez de calcular en tiempo de ejecución qué tomas "deberían" existir a partir del patrón de horario, se **materializa** una fila por toma programada en la tabla `dose_event`, creada por adelantado con estado `PENDING` y actualizada a `TAKEN` / `SKIPPED` / `SNOOZED` cuando el usuario actúa.

**Por qué:** el Home necesita responder "¿cuál es mi próxima toma?" y "¿cuántas de 5 ya tomé hoy?" (`001-home-page-ui.md`, secciones 1 y 3) con una consulta simple y rápida; el Historial necesita pintar el estado de **cada día del calendario** (`003-adherence-history-ui.md`, sección 4.2) sin recalcular patrones de horario sobre la marcha. Materializar las tomas convierte ambas consultas en un `SELECT` directo sobre `dose_event`, en vez de una simulación del patrón de horario en cada render. El costo es que un proceso en segundo plano (WorkManager) debe generar el horizonte de tomas futuras periódicamente — ver pendiente en sección 11.

### 3.2 El historial refleja la información actual del medicamento (sin snapshot)

`dose_event` **no** copia el nombre, dosis u hora del medicamento en el momento de crearse; solo guarda una referencia (`medication_id`) al registro vigente. Si el usuario corrige un dato mal capturado (ej. el nombre del medicamento), todas las tomas históricas —pasadas y futuras— muestran el dato corregido de inmediato.

**Por qué:** esta es una decisión explícita del producto para permitir corregir registros erróneos sin dejar rastro de datos "incorrectos" en el historial — el usuario puede editar cualquier dato de un medicamento ya registrado, y esa corrección debe verse reflejada en todo su historial. `004-medication-detail-edit-ui.md` (sección 6) coincide con esta decisión.

**El matiz que hay que precisar:** "sin snapshot" no significa que `dose_event` no fije nada. `scheduled_at` y `status` **sí** son datos propios del evento, materializados al crearse y actualizados solo por la acción del usuario (Tomado/Omitido/Pospuesto) — esa es la hora y el estado con que ocurrió la toma, y no se recalculan al editar el medicamento. Lo que **no** se snapshotea es nombre, forma y dosis: esos se leen siempre del `medication` vigente vía `JOIN` al momento de renderizar, nunca se copian a `dose_event`.

La consecuencia práctica es que **eliminar** un medicamento (`ON DELETE CASCADE` desde `medication` hacia `dose_event`) borra también su historial — por eso `004-medication-detail-edit-ui.md` (sección 7) ofrece **Archivar** como la vía que sí preserva el historial: un medicamento archivado conserva su fila en `medication` (con `status = ARCHIVED`) y por lo tanto conserva también sus `dose_event`. Ver secciones 3.4 y 3.5 para el contrato completo de editar y eliminar.

### 3.3 Auditoría con `created_at` / `updated_at`

Toda tabla que representa un registro editable por el usuario (`medication`, `schedule`, `dose_event`, perfiles, etc.) incluye `created_at` y `updated_at` en epoch millis (UTC).

**Por qué:** dado que el historial ahora es editable (decisión 3.2), `updated_at` en `dose_event` y `medication` es lo que permite distinguir "una toma que ocurrió tal cual" de "un registro que fue corregido después", útil tanto para depuración como para una futura auditoría o sincronización por última-escritura-gana (sección 7).

**`created_at` y `updated_at` no son editables por el usuario:** `created_at` se fija una sola vez al insertar la fila y nunca vuelve a cambiar; `updated_at` lo escribe la capa de datos automáticamente en cada guardado, nunca a partir de una entrada del usuario. Ninguno de los dos aparece como campo en el formulario de edición (`004-medication-detail-edit-ui.md`, sección 5.1) — son metadatos internos de auditoría, no datos de producto.

### 3.4 Editar un medicamento: qué se regenera y qué no

Contrato de la operación de guardado desde `004-medication-detail-edit-ui.md` (sección 5), consistente con la decisión 3.2:

- **Cambios en nombre, forma, dosis, foto o notas:** un solo `UPDATE` sobre `medication`. No tienen ningún efecto sobre `dose_event` — el historial los recoge de inmediato porque los lee en vivo (decisión 3.2).
- **Cambios en el patrón de horario (`schedule`) o en las fechas de tratamiento (`start_date` / `end_date`):** se borran y regeneran únicamente los `dose_event` con `status = 'PENDING'` **y** `scheduled_at` futuro respecto al momento de guardar. Las tomas ya actuadas (`TAKEN` / `SKIPPED` / `SNOOZED` con historial) y las tomas pasadas no se tocan.
- Los `reminder_alarm` asociados a las tomas futuras regeneradas se cancelan y se reprograman (sección 5.7).
- La idempotencia de la regeneración la sostiene el índice único `(medication_id, scheduled_at)` de la sección 5.6: el job de horizonte no puede duplicar una toma que ya existe para ese instante.

### 3.5 Eliminar un medicamento

Eliminar es una operación **totalmente destructiva**, sin la opción "opcional" de conservar el historial que se planteaba en versiones anteriores de `004-medication-detail-edit-ui.md` (sección 7): borra el medicamento y, en cascada, `schedule` → `schedule_time` / `schedule_day_of_week`, y `dose_event` → `reminder_alarm`.

- En el MVP (sin backend de sincronización), el borrado es físico: `DELETE FROM medication WHERE id = ?` con las cascadas de `ON DELETE CASCADE` ya definidas en la sección 5.
- Cuando exista sincronización (modo cuidador), el borrado local primero marca `deleted_at` como *tombstone* en las tablas sincronizables (sección 7) y la purga física ocurre después de confirmar que el backend recibió el borrado — no cambia el comportamiento visible para el usuario, solo pospone la limpieza física.
- Esta es la vía para un registro dado de alta por error (nombre equivocado, medicamento duplicado); un tratamiento que simplemente terminó usa **Archivar** en su lugar, que preserva el historial (sección 3.2).

### 3.6 Ciclo de vida de una toma: vencimiento

Ni `003-adherence-history-ui.md` (sección 4.2) ni la agregación diaria de la sección 8 (versiones anteriores) cubrían el día en curso: con todas las tomas de hoy todavía en `PENDING`, "ninguna `TAKEN`" pintaba el día actual como Omitido, igual que un día pasado desatendido — el esquema tampoco definía qué le pasa a un `PENDING` cuya hora ya quedó atrás (`contradicciones.md`, A3).

**Decisión (2026-08-30):** una toma vence **1 minuto** después de su hora si nadie respondió, y ese vencimiento se materializa como un estado propio, `MISSED`, distinto de `SKIPPED` (que es el usuario pulsando "Omitido" explícitamente). Una toma vencida sigue siendo actuable: si el usuario la confirma después, pasa a `TAKEN` con su `acted_at` real, igual que cualquier otra.

**Instante límite (`deadline`) de una toma:**

| `status` | `deadline` |
|---|---|
| `PENDING` | `scheduled_at + GRACE_MS` |
| `SNOOZED` | `snoozed_until + GRACE_MS` |

`GRACE_MS = DOSE_GRACE_MINUTES × 60_000`, con `DOSE_GRACE_MINUTES = 1`. Es una **constante de dominio** (no una columna de `app_settings` ni una opción en Ajustes) — cambiarla en el futuro es una línea de código, no una migración. En SQL se expresa como `COALESCE(snoozed_until, scheduled_at) + :graceMs`, válido porque `snoozed_until` solo tiene valor cuando `status = 'SNOOZED'`.

- **Vigente** (todavía se espera respuesta): `status IN ('PENDING','SNOOZED') AND :now < deadline`.
- **Vencida**: `status IN ('PENDING','SNOOZED') AND :now >= deadline` → se materializa como `MISSED`, con `acted_at` en `NULL` porque nadie actuó.
- Las tomas `PRN` no entran en esta máquina de estados: nacen directamente `TAKEN` (`source = 'PRN_MANUAL'`, sección 5.6) y nunca pasan por `PENDING`.

**Quién escribe `MISSED`:** las consultas de la sección 8 **nunca confían en `status = 'PENDING'` a secas** — siempre evalúan el predicado de vigencia contra `:now`, así que la UI es correcta aunque ningún job haya corrido todavía. La escritura del estado es solo para convergencia y durabilidad:

- **Primario:** la alarma de la toma (`AlarmManager`, sección 5.7) tiene un disparo en `deadline` que escribe `status = 'MISSED'`. Ese disparo **no** apaga la notificación persistente: la toma sigue siendo actuable, así que la notificación sigue repitiéndose (ver "Repetición de la notificación persistente", más abajo).
- **Respaldo:** un barrido en el job de horizonte de `dose_event` (WorkManager, sección 11) y al abrir la app, para lo que la alarma perdió (dispositivo apagado, Doze, reinicio):
  ```sql
  UPDATE dose_event SET status = 'MISSED', updated_at = :now
  WHERE status IN ('PENDING','SNOOZED')
    AND COALESCE(snoozed_until, scheduled_at) + :graceMs <= :now
    AND deleted_at IS NULL;
  ```
  WorkManager tiene un mínimo periódico de 15 minutos, por lo que este barrido no puede ser el mecanismo canónico de vencimiento, solo su red de seguridad.

**Repetición de la notificación persistente (`contradicciones.md`, D1):** en una versión anterior la repetición se apagaba en `deadline`. Con `DOSE_GRACE_MINUTES = 1` y `app_settings.reminder_repeat_minutes = 5` (default), la notificación nunca llegaba a repetirse, lo que contradecía `001-PastiYa_Especificaciones.md` (sección 2.3: "repetirse hasta que el usuario responda") y `006-settings-ui.md` (sección 6).

**Decisión (2026-11-28):** el default de `reminder_repeat_minutes` se queda en **5**. Vencimiento y repetición son **independientes**: el vencimiento (`MISSED`) es una regla del historial; la repetición es una regla de la notificación.

- La notificación se muestra en `scheduled_at` (o `snoozed_until`) y se repite cada `reminder_repeat_minutes` mientras la toma no tenga respuesta, **incluso después de pasar a `MISSED`**.
- La repetición termina, y `reminder_alarm.is_active` pasa a `false`, en cuanto ocurra lo primero de esto:
  1. el usuario responde (Tomado / Omitido / Pospuesto, desde la notificación o desde la app);
  2. se dispara la notificación de la siguiente toma programada del mismo medicamento, que reemplaza a la anterior;
  3. termina el día local de la toma (medianoche de `scheduled_date`).

  Al terminar por (2) o (3), la notificación se retira, pero la toma `MISSED` sigue confirmable desde el Home (`001-home-page-ui.md`, sección 4.2).
- "Pospuesto" silencia la notificación hasta `snoozed_until`; ahí vuelve a mostrarse y a repetirse con las mismas reglas.

**Tope de `snooze_count` (`contradicciones.md`, A4):** ningún documento limitaba cuántas veces se puede posponer la misma toma, lo que dejaba sin definir qué pasa cuando el usuario pospone repetidamente sin nunca responder.

**Decisión (2026-11-21):** una toma se puede posponer un máximo de **3 veces** (constante de dominio `MAX_SNOOZE_COUNT = 3`, mismo tratamiento que `DOSE_GRACE_MINUTES` — no es una opción de `app_settings`). Al llegar a `snooze_count = 3`, el botón "Pospuesto" deja de ofrecerse para esa toma — solo quedan "Tomado" y "Omitido" (`001-home-page-ui.md`, sección 3). No hay un estado ni comportamiento nuevo al alcanzar el tope: si de todas formas nadie responde, esa tercera posposición vence igual que cualquier otra `SNOOZED`, por la tabla de `deadline` de más arriba, y pasa a `MISSED`.

### 3.7 Las tomas PRN no participan en la agregación diaria (Completo / Parcial / Omitido / Sin datos)

Una toma PRN nace `TAKEN` (sección 3.6) sin `scheduled_at` programado contra el cual medir nada. Si entrara en el `total`/`TAKEN` de las agregaciones diarias de la sección 8, un día en el que el usuario solo tomó un PRN — sin ningún medicamento programado ese día — se pintaría **Completo**, lo cual no tiene sentido: no había nada programado que cumplir (`contradicciones.md`, A7).

**Decisión (2026-09-03):** las consultas agregadas por día de la sección 8 (progreso del Home y estado del calendario) excluyen `source = 'PRN_MANUAL'` — una toma PRN nunca entra en el `total` ni en el conteo de `TAKEN` de esas agregaciones. Esto ya estaba implícito en `003-adherence-history-ui.md` (sección 4.2): "Completo" se define como "todas las tomas **programadas**", y una PRN no es programada. Consecuencia directa: un día con un único PRN tomado y ningún medicamento programado cae en **Sin datos** (ya definido como "sin medicamentos programados") — no hace falta un sexto estado. Las tomas PRN siguen apareciendo, sin filtrar, en las consultas de detalle no agregadas (lista del Home, detalle del día en el calendario); solo se excluyen del cálculo del estado/progreso del día.

---

## 4. Diagrama conceptual

```
user_profile ──1:N── medication ──1:1── schedule ──1:N── schedule_time
      │                   │                   └──1:N── schedule_day_of_week
      │                   │
      │                   ├──1:N── dose_event ──1:1── reminder_alarm
      │                   │
      │                   ├──1:1── medication_inventory ──1:N── inventory_movement   [Fase 2]
      │                   └──1:1── medication_code ──N:N── drug_interaction          [Fase 2]
      │
      ├──1:N── caregiver_link                                                        [Fase 2]
      └──1:1── app_settings (active_profile_id)

subscription (fila única, sin relación)                                              [Fase 2]
```

---

## 5. Entidades del MVP

### 5.1 `user_profile`

Representa tanto al dueño de la cuenta (creado en `008-onboarding-ui.md`, sección 3) como, a futuro, a cada paciente que un cuidador gestiona (`003-adherence-history-ui.md`, sección 6; `007-navigation-ui.md`, sección 6).

| Campo | Tipo | Nulo | Descripción |
|---|---|---|---|
| `id` | INTEGER PK | No | Autoincremental |
| `display_name` | TEXT | No | Nombre usado en el saludo del Home (`001-home-page-ui.md`, sección 1) |
| `age` | INTEGER | Sí | Opcional, capturado en onboarding (`008-onboarding-ui.md`, sección 3.2) |
| `avatar_uri` | TEXT | Sí | Foto de perfil (`006-settings-ui.md`, sección 4) |
| `is_primary` | BOOLEAN | No | `true` para el perfil del dueño de la cuenta; `false` para pacientes vinculados en modo cuidador |
| `created_at` | INTEGER | No | Epoch millis |
| `updated_at` | INTEGER | No | Epoch millis |

**Por qué `is_primary` (aquí) y `active_profile_id` (sección 5.8, `app_settings`) son MVP aunque el modo cuidador sea Premium/Fase 2 (`contradicciones.md`, B4):** ninguna de las dos columnas depende del backend de sincronización — son metadatos puramente locales. `is_primary` distingue al dueño de la cuenta desde el primer perfil que crea el onboarding (`008-onboarding-ui.md`, sección 3), antes de que exista ningún paciente vinculado; `active_profile_id` es solo "cuál de mis filas locales de `user_profile` estoy viendo ahora", útil incluso con un único perfil. Lo que sí requiere backend — y por eso queda en Fase 2 — es `caregiver_link` (sección 6.1): la tabla que vincula la cuenta de un cuidador con la de otro usuario en otro dispositivo.

### 5.2 `medication`

| Campo | Tipo | Nulo | Descripción |
|---|---|---|---|
| `id` | INTEGER PK | No | Autoincremental |
| `profile_id` | INTEGER FK → `user_profile.id` (`CASCADE`) | No | Dueño del medicamento |
| `name` | TEXT | No | Nombre libre (`002-medication-registration-ui.md`, sección 3) |
| `form` | TEXT (enum `MedicationForm`) | No | `PILL`, `SYRUP`, `INJECTION`, `DROPS`, `OTHER` |
| `dose_amount` | REAL | No | Cantidad numérica |
| `dose_unit` | TEXT (enum `DoseUnit`) | No | `TABLET`, `CAPSULE`, `ML`, `UNIT`, `DROP`, `MG`, `OTHER` — la unidad depende de `form` (tabla de unidades permitidas abajo), validado en la capa de dominio, no en la base de datos |
| `photo_uri` | TEXT | Sí | Foto del medicamento o caja |
| `notes` | TEXT | Sí | Instrucciones especiales (`002-medication-registration-ui.md`, sección 5) |
| `start_date` | TEXT | No | Fecha ISO `YYYY-MM-DD`, por defecto hoy |
| `end_date` | TEXT | Sí | Fecha ISO, opcional |
| `status` | TEXT (enum `MedicationStatus`) | No | `ACTIVE`, `ARCHIVED` (`004-medication-detail-edit-ui.md`, sección 7) |
| `created_at` | INTEGER | No | No editable por el usuario (sección 3.3) |
| `updated_at` | INTEGER | No | No editable por el usuario; la escribe la capa de datos en cada guardado (sección 3.3) |

**Todos los demás campos de esta tabla son editables** desde `004-medication-detail-edit-ui.md` (sección 5) una vez creado el registro, **salvo `profile_id`**.

**Un medicamento no cambia de perfil (`contradicciones.md`, D4):** `profile_id` se fija al crear el medicamento y no se puede modificar. No aparece en el formulario de edición. Esto es lo que hace segura la copia denormalizada de `dose_event.profile_id` (sección 5.6): como nunca cambia, no hay que actualizar N filas de historial. Si un medicamento se registró en el perfil equivocado, se elimina y se vuelve a registrar en el perfil correcto (sección 3.5).

**Unidades de dosis permitidas por forma (`contradicciones.md`, D5):** `002-medication-registration-ui.md` (sección 3) pide adaptar la unidad a la forma elegida. Este mapeo lo aplica la capa de dominio (`MedicationForm.allowedDoseUnits`). La primera unidad de cada fila es la que el selector propone por defecto.

| `form` | Unidades permitidas (la primera es el default) |
|---|---|
| `PILL` | `TABLET`, `CAPSULE`, `MG` |
| `SYRUP` | `ML` |
| `INJECTION` | `ML`, `UNIT` |
| `DROPS` | `DROP`, `ML` |
| `OTHER` | `OTHER`, `TABLET`, `CAPSULE`, `ML`, `UNIT`, `DROP`, `MG` |

La forma `PILL` ("pastilla" en la UI) abarca tabletas y cápsulas; no hay una forma `CAPSULE` aparte. La cápsula es una **unidad** de dosis ("1 cápsula", como en `referencias/referencia-homepage.png`), no otra forma farmacéutica con su propio ícono o flujo.

**Índices:** `(profile_id, status)` — consulta más frecuente: "medicamentos activos de este perfil" (usada por Home y por la generación del horizonte de `dose_event`).

### 5.3 `schedule`

Un medicamento tiene **un** patrón de horario vigente a la vez (los tres modos de `002-medication-registration-ui.md`, sección 4).

| Campo | Tipo | Nulo | Descripción |
|---|---|---|---|
| `id` | INTEGER PK | No | |
| `medication_id` | INTEGER FK → `medication.id` (`CASCADE`), UNIQUE | No | Relación 1:1 con el medicamento |
| `schedule_type` | TEXT (enum `ScheduleType`) | No | `FIXED`, `IRREGULAR`, `PRN` |
| `day_pattern` | TEXT (enum `DayPattern`) | Sí | `EVERY_DAY` (implícito en `FIXED`), `ALTERNATE_DAYS`, `WEEKDAYS`, `SPECIFIC_DAYS` (estos tres solo en `IRREGULAR`); `null` en `PRN` |
| `time_mode` | TEXT (enum `TimeMode`) | Sí | `INTERVAL` (ej. "cada 8 horas") o `SPECIFIC_TIMES` (horas puntuales); `null` en `PRN` |
| `interval_hours` | INTEGER | Sí | Usado solo si `time_mode = INTERVAL` |
| `interval_start_minute` | INTEGER | Sí | Minuto del día (0–1439) de la primera toma del intervalo |
| `alternate_anchor_date` | TEXT | Sí | Fecha ISO ancla para calcular días alternos cuando `day_pattern = ALTERNATE_DAYS` |
| `created_at` | INTEGER | No | |
| `updated_at` | INTEGER | No | Cambios aquí disparan el aviso de `004-medication-detail-edit-ui.md`, sección 6, y la regeneración de `dose_event` futuros |

### 5.4 `schedule_time`

Horas del día configuradas cuando `time_mode = SPECIFIC_TIMES` (una fila por hora; varias tomas al día → varias filas).

| Campo | Tipo | Nulo | Descripción |
|---|---|---|---|
| `id` | INTEGER PK | No | |
| `schedule_id` | INTEGER FK → `schedule.id` (`CASCADE`) | No | |
| `minute_of_day` | INTEGER | No | 0–1439 |

**Índice único:** `(schedule_id, minute_of_day)` — evita duplicar la misma hora dos veces en un mismo horario.

### 5.5 `schedule_day_of_week`

Días específicos cuando `day_pattern = SPECIFIC_DAYS` ("N veces por semana", `002-medication-registration-ui.md`, sección 4.2).

| Campo | Tipo | Nulo | Descripción |
|---|---|---|---|
| `id` | INTEGER PK | No | |
| `schedule_id` | INTEGER FK → `schedule.id` (`CASCADE`) | No | |
| `day_of_week` | INTEGER | No | 1–7, ISO-8601 (1 = lunes) |

**Índice único:** `(schedule_id, day_of_week)`.

### 5.6 `dose_event`

Núcleo del historial de adherencia (`001-PastiYa_Especificaciones.md`, sección 2.5). Ver decisiones 3.1 y 3.2.

| Campo | Tipo | Nulo | Descripción |
|---|---|---|---|
| `id` | INTEGER PK | No | |
| `medication_id` | INTEGER FK → `medication.id` (`CASCADE`) | No | |
| `profile_id` | INTEGER FK → `user_profile.id` (`CASCADE`) | No | Denormalizado desde `medication.profile_id` para filtrar por paciente sin `JOIN` (`003-adherence-history-ui.md`, sección 6). Nunca se desincroniza porque `medication.profile_id` es inmutable (sección 5.2) |
| `scheduled_at` | INTEGER | No | Epoch millis de la toma programada. En tomas `PRN` (sin horario), se fija igual al momento en que el usuario la registró manualmente |
| `scheduled_date` | TEXT | No | Fecha local `YYYY-MM-DD`, derivada de `scheduled_at`; indexada para agrupar por día en Home y Historial |
| `status` | TEXT (enum `DoseStatus`) | No | `PENDING`, `TAKEN`, `SKIPPED`, `SNOOZED`, `MISSED` (los tres primeros mapean directo a los botones de acción, `001-home-page-ui.md`, sección 3; `MISSED` lo escribe el sistema al vencer una `PENDING`/`SNOOZED` sin respuesta — sección 3.6) |
| `acted_at` | INTEGER | Sí | Momento en que el usuario confirmó/omitió/pospuso; `NULL` en `MISSED`, porque nadie actuó. Una toma `MISSED` sigue siendo actuable: si el usuario la confirma después, pasa a `TAKEN` con `acted_at` real (sección 3.6) |
| `snoozed_until` | INTEGER | Sí | Próximo recordatorio si `status = SNOOZED` |
| `snooze_count` | INTEGER | No | Default `0`; cuántas veces se pospuso esta toma. Tope de `MAX_SNOOZE_COUNT = 3` (sección 3.6): al llegar a 3, el botón "Pospuesto" deja de ofrecerse |
| `source` | TEXT (enum `DoseSource`) | No | `SCHEDULED` (generada por el patrón de horario) o `PRN_MANUAL` (registrada a mano, `002-medication-registration-ui.md`, sección 4.3) |
| `created_at` | INTEGER | No | No editable por el usuario (sección 3.3) |
| `updated_at` | INTEGER | No | No editable por el usuario; se actualiza en cada cambio de `status` (sección 3.3) |

**Índices:**
- **Único** `(medication_id, scheduled_at)` — evita duplicar la generación de una misma toma programada (idempotencia del job de horizonte, ver sección 11).
- `(profile_id, scheduled_date)` — consulta base del Historial (agrupar por día) y de la lista del Home ("Hoy" / "Ayer" / fecha).
- `(status, scheduled_at)` — consulta de "próxima toma pendiente" en el Home.

### 5.7 `reminder_alarm`

Enlaza cada `dose_event` con la alarma/tarea de notificación persistente (`001-PastiYa_Especificaciones.md`, sección 2.3), necesaria para poder cancelar y reprogramar cuando se edita un horario (`004-medication-detail-edit-ui.md`, sección 6).

| Campo | Tipo | Nulo | Descripción |
|---|---|---|---|
| `id` | INTEGER PK | No | |
| `dose_event_id` | INTEGER FK → `dose_event.id` (`CASCADE`), UNIQUE | No | Relación 1:1 |
| `alarm_request_code` | INTEGER | No | Identificador único usado con `AlarmManager`/`WorkManager` |
| `trigger_at` | INTEGER | No | Epoch millis del próximo disparo: primero el aviso, luego el `deadline` (que escribe `MISSED`) y luego cada repetición |
| `repeat_interval_minutes` | INTEGER | Sí | Minutos entre repeticiones. Es una **copia** de `app_settings.reminder_repeat_minutes` tomada al programar la alarma; `NULL` = sin repetición |
| `is_active` | BOOLEAN | No | `false` cuando termina la repetición (el usuario responde, llega la siguiente toma del mismo medicamento o termina el día de la toma, sección 3.6) o cuando se cancela la alarma por una edición. Llegar al `deadline` **no** la desactiva |

**Cuál intervalo de repetición gana (`contradicciones.md`, D2):** `app_settings.reminder_repeat_minutes` es la preferencia del usuario y sirve de default; `reminder_alarm.repeat_interval_minutes` es la copia congelada que usa cada alarma ya programada. Cambiar la preferencia en Ajustes afecta a las alarmas que se programen desde ese momento. Las alarmas ya activas conservan su copia.

**Contrato de la notificación (`contradicciones.md`, D6):** `reminder_alarm` solo guarda el enlace a la toma (`dose_event_id`) y los tiempos de disparo. El contenido de la notificación se lee en vivo de `dose_event` + `medication` en cada disparo, sin snapshot, por la misma razón que el historial (sección 3.2):

- **Contenido:** nombre del medicamento, dosis y hora programada (igual que la tarjeta de próxima toma, `001-home-page-ui.md`, sección 3).
- **Acciones:** Tomado / Omitido / Pospuesto (`001-PastiYa_Especificaciones.md`, sección 2.4). "Pospuesto" no se ofrece si la toma ya llegó a `MAX_SNOOZE_COUNT` ni si ya está `MISSED`, porque posponer una toma ya vencida no tiene sentido. Las acciones escriben el mismo cambio de estado que los botones del Home.
- **Al tocar el cuerpo** de la notificación, la app abre Inicio (`007-navigation-ui.md`, sección 9).
| `created_at` | INTEGER | No | |
| `updated_at` | INTEGER | No | |

### 5.8 `app_settings`

Fila única (`id = 1` fijo) con las preferencias de `006-settings-ui.md`.

| Campo | Tipo | Nulo | Descripción |
|---|---|---|---|
| `id` | INTEGER PK | No | Siempre `1` |
| `font_size_level` | TEXT (enum `FontSizeLevel`) | No | `NORMAL`, `LARGE` — 2 niveles únicamente, alineado con las 2 escalas tipográficas de `003-design.md` (secciones 5.1 y 5.2; `contradicciones.md`, A5) |
| `high_contrast_enabled` | BOOLEAN | No | Default `false` (sección 3.2) |
| `voice_readout_enabled` | BOOLEAN | No | Default `false` (sección 3.3) |
| `app_language` | TEXT (enum `AppLanguage`) | No | `SYSTEM`, `ES`, `EN` — default `SYSTEM` (sigue el idioma del dispositivo; cualquier idioma del sistema que no sea `ES`/`EN` cae a `ES`). `ES`/`EN` son la elección manual explícita del usuario (sección 3.4) |
| `notification_sound_uri` | TEXT | Sí | Sección 6 |
| `vibration_enabled` | BOOLEAN | No | Default `true` |
| `reminder_repeat_minutes` | INTEGER | No | Default `5`, repetición de notificación persistente. Es independiente de `DOSE_GRACE_MINUTES` (sección 3.6) y se copia a `reminder_alarm.repeat_interval_minutes` al programar cada alarma (sección 5.7) |
| `default_snooze_minutes` | INTEGER | No | Default `15`, duración de "Pospuesto" |
| `active_profile_id` | INTEGER FK → `user_profile.id` (`SET_NULL`) | Sí | Perfil activo, persiste entre Inicio e Historial (`007-navigation-ui.md`, sección 6) |
| `onboarding_completed` | BOOLEAN | No | Default `false` (`008-onboarding-ui.md`, sección 5) |
| `updated_at` | INTEGER | No | |

---

## 6. Entidades Premium (Fase 2)

Estas tablas **no se implementan en el MVP**; se documentan ahora para que su llegada no requiera rediseñar el esquema existente. Todas cuelgan de tablas del MVP sin modificarlas.

### 6.1 `caregiver_link` — Modo cuidador (`001-...`, sección 3.2; `006-settings-ui.md`, sección 5)

| Campo | Tipo | Nulo | Descripción |
|---|---|---|---|
| `id` | INTEGER PK | No | |
| `patient_profile_id` | INTEGER FK → `user_profile.id` (`CASCADE`) | No | Perfil de paciente vinculado |
| `caregiver_remote_user_id` | TEXT | No | Id de la cuenta cuidadora en el backend |
| `invite_code` | TEXT | Sí | Código de invitación pendiente de aceptar |
| `status` | TEXT (enum `CaregiverLinkStatus`) | No | `PENDING`, `ACTIVE`, `REVOKED` |
| `linked_at` | INTEGER | Sí | |
| `created_at` / `updated_at` | INTEGER | No | |

### 6.2 `medication_inventory` + `inventory_movement` — Control de inventario (`001-...`, sección 3.1)

| Tabla | Campo | Tipo | Nulo | Descripción |
|---|---|---|---|---|
| `medication_inventory` | `id` | INTEGER PK | No | |
| | `medication_id` | FK → `medication.id` (`CASCADE`), UNIQUE | No | |
| | `units_remaining` | REAL | No | Calculado a partir de `inventory_movement` |
| | `reorder_threshold` | REAL | No | Umbral de aviso de recompra |
| | `last_calculated_at` | INTEGER | No | |
| `inventory_movement` | `id` | INTEGER PK | No | |
| | `inventory_id` | FK → `medication_inventory.id` (`CASCADE`) | No | |
| | `dose_event_id` | FK → `dose_event.id` (`SET_NULL`) | Sí | Toma que originó el descuento, si aplica |
| | `quantity_delta` | REAL | No | Negativo = consumo, positivo = recompra |
| | `reason` | TEXT (enum `InventoryMovementReason`) | No | `DOSE_TAKEN`, `MANUAL_REFILL`, `MANUAL_ADJUSTMENT` |
| | `created_at` | INTEGER | No | |

### 6.3 `medication_code` + `drug_interaction` — Detección de interacciones (`001-...`, sección 3.1)

| Tabla | Campo | Tipo | Nulo | Descripción |
|---|---|---|---|---|
| `medication_code` | `id` | INTEGER PK | No | |
| | `medication_id` | FK → `medication.id` (`CASCADE`), UNIQUE | No | |
| | `rxnorm_code` | TEXT | Sí | Código en catálogo externo (RxNorm o equivalente en español) |
| | `source` | TEXT | No | Default `RXNORM` |
| `drug_interaction` | `id` | INTEGER PK | No | Catálogo cacheado, no es dato del usuario |
| | `code_a` / `code_b` | TEXT | No | Par de códigos en interacción |
| | `severity` | TEXT (enum `InteractionSeverity`) | No | `LOW`, `MODERATE`, `HIGH` |
| | `description` | TEXT | No | Texto informativo (nunca prescriptivo, disclaimer sección 4 de especificaciones) |
| | `source_reference` | TEXT | No | Fuente verificada |
| | `cached_at` | INTEGER | No | |

**Índice único** en `drug_interaction`: `(code_a, code_b)`.

### 6.4 `subscription` — Suscripción Premium (`006-settings-ui.md`, sección 7)

Fila única (`id = 1`).

| Campo | Tipo | Nulo | Descripción |
|---|---|---|---|
| `id` | INTEGER PK | No | Siempre `1` |
| `plan` | TEXT (enum `SubscriptionPlan`) | No | `FREE`, `PREMIUM` |
| `status` | TEXT (enum `SubscriptionStatus`) | No | `ACTIVE`, `EXPIRED`, `CANCELED` |
| `renews_at` | INTEGER | Sí | |
| `store_purchase_token` | TEXT | Sí | Token de la tienda (Play Billing) |
| `updated_at` | INTEGER | No | |

---

## 7. Estrategia de sincronización (modo cuidador)

`002-arquitectura.md` (sección 6) establece que Room sigue siendo la fuente principal y el backend actúa solo como capa de sincronización. Para no crear tablas paralelas de "cola de sincronización", se agrega una **convención de campos** a las tablas que realmente necesitan sincronizarse entre cuenta paciente y cuenta cuidadora: `user_profile`, `medication`, `schedule`, `schedule_time`, `schedule_day_of_week` y `dose_event`.

| Campo | Tipo | Nulo | Descripción |
|---|---|---|---|
| `remote_id` | TEXT | Sí | Id asignado por el backend; `null` mientras el registro no se ha sincronizado nunca |
| `sync_status` | TEXT (enum `SyncStatus`) | No | `PENDING_SYNC`, `SYNCED`, `SYNC_ERROR`. Default `PENDING_SYNC` |
| `deleted_at` | INTEGER | Sí | *Tombstone*: se marca en vez de borrar físicamente, para poder propagar el borrado al backend antes de purgar la fila local |

**Por qué no tablas nuevas:** una tabla de "outbox" de sincronización separada duplicaría el estado (¿qué pasa si la fila se edita otra vez antes de sincronizar la anterior?). Campos directos en la propia tabla mantienen una única fuente de verdad por registro y sincronización.

**Por qué tombstone y no `DELETE` físico en tablas sincronizables:** un borrado físico local no tiene forma de comunicarle al backend "esto se borró" en el siguiente ciclo de sincronización; `deleted_at` sí. La purga física ocurre después de confirmar que el backend recibió el borrado.

Las tablas puramente locales sin contraparte remota (`app_settings`, `reminder_alarm`, inventario, interacciones, `subscription`) no llevan estos campos.

---

## 8. Consultas por pantalla (validación de cobertura)

| Pantalla | Necesidad | Consulta que la resuelve |
|---|---|---|
| Home — saludo y progreso del día | "3 de 5 medicamentos tomados hoy" | `COUNT(*) GROUP BY status` sobre `dose_event WHERE profile_id = ? AND scheduled_date = hoy AND source != 'PRN_MANUAL'`; el denominador (5) incluye tomas ya vencidas (`MISSED`), el numerador (3) cuenta solo `TAKEN` (sección 3.6). Las tomas PRN quedan fuera del cálculo (sección 3.7) |
| Home — tarjeta de próxima toma | Siguiente toma **vigente** (no vencida) | `SELECT ... FROM dose_event WHERE profile_id = ? AND deleted_at IS NULL AND status IN ('PENDING','SNOOZED') AND :now < COALESCE(snoozed_until, scheduled_at) + :graceMs ORDER BY COALESCE(snoozed_until, scheduled_at) ASC LIMIT 1`, `JOIN medication`. Filtrar solo por `status = 'PENDING'` es incorrecto: excluiría una toma pospuesta cuyo `snoozed_until` ya venció y mostraría como pendiente una que en realidad ya venció (sección 3.6) |
| Home — lista agrupada por fecha | Tomas recientes con estado | `SELECT ... FROM dose_event JOIN medication WHERE profile_id = ? ORDER BY scheduled_date DESC, scheduled_at ASC` |
| Home — indicador de adherencia semanal | % de adherencia últimos 7 días | Misma consulta que "Avance — adherencia del período", con el rango de los últimos 7 días |
| Medicamentos — lista | Activos (orden alfabético) + archivados | `SELECT ... FROM medication WHERE profile_id = ? ORDER BY status, name COLLATE NOCASE` (`009-medications-list-ui.md`); el resumen de horario sale de `MedicationWithSchedule` (sección 9) |
| Avance — adherencia del período | % = `TAKEN` ÷ resueltas | `SUM(status='TAKEN') / SUM(status IN ('TAKEN','SKIPPED','MISSED'))` sobre `dose_event WHERE profile_id = ? AND source = 'SCHEDULED' AND deleted_at IS NULL AND scheduled_date BETWEEN ? AND ?`. Las vigentes y las futuras no entran en el denominador porque siguen en `PENDING`/`SNOOZED`; el barrido de la sección 3.6 debe haber corrido antes (o aplicarse el predicado de vencimiento contra `:now`). Denominador 0 → "Sin datos" (`010-progress-ui.md`, sección 2) |
| Avance — adherencia por medicamento | % por medicamento activo | La misma agregación, con `GROUP BY medication_id` y `JOIN medication WHERE status = 'ACTIVE'`, ordenada de menor a mayor % |
| Avance — racha | Días Completo consecutivos | Reutiliza la agregación diaria del calendario (fila "Historial — estado por día"), recorrida en memoria hacia atrás desde ayer; Sin datos se salta, Parcial/Omitido rompen (`010-progress-ui.md`, sección 3.3) |
| Historial — estado por día del calendario | Completo / Parcial / **En curso** / Omitido / Sin datos | agregación por `scheduled_date` (sección 3.6) **excluyendo `source = 'PRN_MANUAL'`** (sección 3.7): `total = 0` o fecha futura → Sin datos; fecha = hoy y `SUM(vigente) > 0` → **En curso**; `SUM(status='TAKEN') = total` → Completo; `SUM(status='TAKEN') > 0` → Parcial; resto → Omitido. `MISSED` y `SKIPPED` cuentan igual (no tomada); un día pasado nunca tiene filas vigentes, así que siempre resuelve a Completo/Parcial/Omitido (`003-adherence-history-ui.md`, sección 4.2). Un día con solo tomas PRN y ningún medicamento programado cae en Sin datos, al quedar `total = 0` tras el filtro |
| Historial — detalle del día seleccionado | Lista del día tocado | `SELECT ... FROM dose_event JOIN medication WHERE profile_id = ? AND scheduled_date = ?` |
| Detalle de medicamento — adherencia reciente | "Tomaste 12 de 14 tomas en los últimos 7 días" | Misma consulta que "Avance — adherencia del período", filtrada por `medication_id` |
| Estado vacío | Usuario sin medicamentos | `COUNT(*) FROM medication WHERE profile_id = ? AND status = 'ACTIVE'` = 0 |
| Ajustes — accesibilidad y notificaciones | Leer/escribir preferencias | `SELECT/UPDATE app_settings WHERE id = 1` |

---

## 9. Notas de implementación en Room

- **Anotaciones:** cada tabla es un `@Entity` con `@PrimaryKey(autoGenerate = true)`; relaciones con `@ForeignKey(onDelete = ForeignKey.CASCADE | SET_NULL)` e `@Index` explícitos para cada FK y cada índice de la sección 5.
- **Enums:** todo enum se persiste como `TEXT` con su nombre (`enumName ↔ TEXT`), nunca como ordinal. Room no admite un `TypeConverter` genérico (`<T : Enum<T>>`): exige un par de métodos concretos por tipo. Por eso hay **una sola** clase `Converters` (`core/database/`) con un par `fromX`/`toX` por enum (`MedicationForm`, `DoseStatus`, `ScheduleType`, etc.), registrada una vez en la base de datos, y no un converter por campo (`contradicciones.md`, D3).
- **Fechas y horas:** instantes como `Long` (epoch millis, UTC); `scheduled_date` como `TEXT` en formato `YYYY-MM-DD` (zona horaria local del dispositivo) para que las consultas de agrupación por día sean comparaciones de texto simples, sin lógica de zona horaria en SQL.
- **`minSdk 24` y `java.time`:** el `build.gradle.kts` actual de `PastiYa-app/app` fija `minSdk = 24`; si los mappers de dominio usan `java.time` (`LocalDate`, `Instant`), es necesario habilitar `coreLibraryDesugaring` (`isCoreLibraryDesugaringEnabled = true` + dependencia `com.android.tools:desugar_jdk_libs`), ya que `java.time` nativo requiere API 26+.
- **DAOs reactivos:** los métodos de lectura devuelven `Flow<T>` (o `Flow<List<T>>`), consistente con MVVM y `StateFlow` en los `ViewModel` (`002-arquitectura.md`, sección 2).
- **Relaciones con `@Transaction`:** clases de relación como `MedicationWithSchedule` (medicamento + `schedule` + `schedule_time` + `schedule_day_of_week`) y `DoseEventWithMedication`, para que el repositorio arme el modelo de dominio completo en una sola consulta transaccional.
- **Migraciones:** `exportSchema = true`, con los JSON de esquema versionados en `app/schemas/`. Versión inicial: `1`. Cualquier cambio posterior a la primera versión publicada requiere una `Migration` explícita, nunca `fallbackToDestructiveMigration()` en producción (perdería historial de adherencia real de un usuario).
- **Dependencias a agregar** (no están hoy en `app/build.gradle.kts`): `androidx.room:room-runtime`, `androidx.room:room-ktx`, `androidx.room:room-compiler` (vía KSP), y el módulo Hilt correspondiente en `core/di` para proveer la instancia de `RoomDatabase` y los DAOs.

---

## 10. DBML — diagrama para dbdiagram.io

Pega el siguiente bloque completo en **https://dbdiagram.io** para visualizar el esquema.

```dbml
Project PastiYa {
  database_type: 'SQLite (Room)'
  Note: 'Esquema de base de datos local (Room) para PastiYa. Tablas MVP + tablas Premium (Fase 2), marcadas en sus notas y agrupadas al final.'
}

// ── Enums ───────────────────────────────────────────────

Enum medication_form {
  PILL
  SYRUP
  INJECTION
  DROPS
  OTHER
}

Enum dose_unit {
  TABLET
  CAPSULE
  ML
  UNIT
  DROP
  MG
  OTHER
}

Enum medication_status {
  ACTIVE
  ARCHIVED
}

Enum schedule_type {
  FIXED
  IRREGULAR
  PRN
}

Enum day_pattern {
  EVERY_DAY
  ALTERNATE_DAYS
  WEEKDAYS
  SPECIFIC_DAYS
}

Enum time_mode {
  INTERVAL
  SPECIFIC_TIMES
}

Enum dose_status {
  PENDING
  TAKEN
  SKIPPED
  SNOOZED
  MISSED
}

Enum dose_source {
  SCHEDULED
  PRN_MANUAL
}

Enum font_size_level {
  NORMAL
  LARGE
}

Enum app_language {
  SYSTEM
  ES
  EN
}

Enum sync_status {
  PENDING_SYNC
  SYNCED
  SYNC_ERROR
}

Enum caregiver_link_status {
  PENDING
  ACTIVE
  REVOKED
}

Enum inventory_movement_reason {
  DOSE_TAKEN
  MANUAL_REFILL
  MANUAL_ADJUSTMENT
}

Enum interaction_severity {
  LOW
  MODERATE
  HIGH
}

Enum subscription_plan {
  FREE
  PREMIUM
}

Enum subscription_status {
  ACTIVE
  EXPIRED
  CANCELED
}

// ── MVP ─────────────────────────────────────────────────

Table user_profile {
  id integer [pk, increment]
  display_name text [not null]
  age integer
  avatar_uri text
  is_primary boolean [not null, default: true]
  remote_id text
  sync_status sync_status [not null, default: 'PENDING_SYNC']
  deleted_at integer
  created_at integer [not null]
  updated_at integer [not null]

  Note: 'Dueño de la cuenta (is_primary=true) y, en Fase 2, pacientes vinculados en modo cuidador.'
}

Table medication {
  id integer [pk, increment]
  profile_id integer [not null]
  name text [not null]
  form medication_form [not null]
  dose_amount real [not null]
  dose_unit dose_unit [not null]
  photo_uri text
  notes text
  start_date text [not null]
  end_date text
  status medication_status [not null, default: 'ACTIVE']
  remote_id text
  sync_status sync_status [not null, default: 'PENDING_SYNC']
  deleted_at integer
  created_at integer [not null]
  updated_at integer [not null]

  indexes {
    (profile_id, status)
  }

  Note: 'Todo campo editable salvo created_at/updated_at (sección 3.3) y profile_id, que es inmutable (sección 5.2). Archivar (status=ARCHIVED) conserva el historial; eliminar borra en cascada dose_event, sin excepción (sección 3.5).'
}

Table schedule {
  id integer [pk, increment]
  medication_id integer [not null, unique]
  schedule_type schedule_type [not null]
  day_pattern day_pattern
  time_mode time_mode
  interval_hours integer
  interval_start_minute integer
  alternate_anchor_date text
  remote_id text
  sync_status sync_status [not null, default: 'PENDING_SYNC']
  deleted_at integer
  created_at integer [not null]
  updated_at integer [not null]

  Note: 'Relación 1:1 con medication. day_pattern/time_mode nulos cuando schedule_type=PRN.'
}

Table schedule_time {
  id integer [pk, increment]
  schedule_id integer [not null]
  minute_of_day integer [not null]
  remote_id text
  sync_status sync_status [not null, default: 'PENDING_SYNC']
  deleted_at integer

  indexes {
    (schedule_id, minute_of_day) [unique]
  }

  Note: 'Horas del día cuando schedule.time_mode = SPECIFIC_TIMES.'
}

Table schedule_day_of_week {
  id integer [pk, increment]
  schedule_id integer [not null]
  day_of_week integer [not null]
  remote_id text
  sync_status sync_status [not null, default: 'PENDING_SYNC']
  deleted_at integer

  indexes {
    (schedule_id, day_of_week) [unique]
  }

  Note: 'Días ISO 1-7 cuando schedule.day_pattern = SPECIFIC_DAYS.'
}

Table dose_event {
  id integer [pk, increment]
  medication_id integer [not null]
  profile_id integer [not null]
  scheduled_at integer [not null]
  scheduled_date text [not null]
  status dose_status [not null, default: 'PENDING']
  acted_at integer
  snoozed_until integer
  snooze_count integer [not null, default: 0]
  source dose_source [not null, default: 'SCHEDULED']
  remote_id text
  sync_status sync_status [not null, default: 'PENDING_SYNC']
  deleted_at integer
  created_at integer [not null]
  updated_at integer [not null]

  indexes {
    (medication_id, scheduled_at) [unique]
    (profile_id, scheduled_date)
    (status, scheduled_at)
  }

  Note: 'Núcleo del historial de adherencia. scheduled_at y status son propios del evento y no se recalculan al editar el medicamento; nombre/forma/dosis se leen en vivo de medication (sin snapshot). Una PENDING/SNOOZED sin respuesta vence 1 minuto después de su hora (constante DOSE_GRACE_MINUTES) y pasa a MISSED; sigue siendo actuable después. Ver secciones 3.2-3.4 y 3.6.'
}

Table reminder_alarm {
  id integer [pk, increment]
  dose_event_id integer [not null, unique]
  alarm_request_code integer [not null]
  trigger_at integer [not null]
  repeat_interval_minutes integer
  is_active boolean [not null, default: true]
  created_at integer [not null]
  updated_at integer [not null]

  Note: 'Enlace con AlarmManager/WorkManager para la notificación persistente (especificaciones 2.3). repeat_interval_minutes es una copia de app_settings.reminder_repeat_minutes tomada al programar. La repetición sigue después de MISSED, hasta que el usuario responde, llega la siguiente toma del mismo medicamento o termina el día (sección 3.6).'
}

Table app_settings {
  id integer [pk]
  font_size_level font_size_level [not null, default: 'NORMAL']
  high_contrast_enabled boolean [not null, default: false]
  voice_readout_enabled boolean [not null, default: false]
  app_language app_language [not null, default: 'SYSTEM']
  notification_sound_uri text
  vibration_enabled boolean [not null, default: true]
  reminder_repeat_minutes integer [not null, default: 5]
  default_snooze_minutes integer [not null, default: 15]
  active_profile_id integer
  onboarding_completed boolean [not null, default: false]
  updated_at integer [not null]

  Note: 'Fila única, id siempre = 1.'
}

// ── Premium (Fase 2) ────────────────────────────────────

Table caregiver_link {
  id integer [pk, increment]
  patient_profile_id integer [not null]
  caregiver_remote_user_id text [not null]
  invite_code text
  status caregiver_link_status [not null]
  linked_at integer
  created_at integer [not null]
  updated_at integer [not null]

  Note: '[Fase 2 · Premium] Vinculación paciente-cuidador (especificaciones 3.2).'
}

Table medication_inventory {
  id integer [pk, increment]
  medication_id integer [not null, unique]
  units_remaining real [not null]
  reorder_threshold real [not null]
  last_calculated_at integer [not null]

  Note: '[Fase 2 · Premium] Control de inventario (especificaciones 3.1).'
}

Table inventory_movement {
  id integer [pk, increment]
  inventory_id integer [not null]
  dose_event_id integer
  quantity_delta real [not null]
  reason inventory_movement_reason [not null]
  created_at integer [not null]

  Note: '[Fase 2 · Premium] Movimientos de inventario (consumo/recompra).'
}

Table medication_code {
  id integer [pk, increment]
  medication_id integer [not null, unique]
  rxnorm_code text
  source text [not null, default: 'RXNORM']

  Note: '[Fase 2 · Premium] Mapeo a catálogo externo para detección de interacciones.'
}

Table drug_interaction {
  id integer [pk, increment]
  code_a text [not null]
  code_b text [not null]
  severity interaction_severity [not null]
  description text [not null]
  source_reference text [not null]
  cached_at integer [not null]

  indexes {
    (code_a, code_b) [unique]
  }

  Note: '[Fase 2 · Premium] Catálogo cacheado de interacciones, informativo — no sustituye criterio médico (especificaciones sección 4).'
}

Table subscription {
  id integer [pk]
  plan subscription_plan [not null, default: 'FREE']
  status subscription_status [not null, default: 'ACTIVE']
  renews_at integer
  store_purchase_token text
  updated_at integer [not null]

  Note: '[Fase 2 · Premium] Fila única, id siempre = 1.'
}

// ── Relaciones ──────────────────────────────────────────

Ref: medication.profile_id > user_profile.id [delete: cascade]
Ref: schedule.medication_id > medication.id [delete: cascade]
Ref: schedule_time.schedule_id > schedule.id [delete: cascade]
Ref: schedule_day_of_week.schedule_id > schedule.id [delete: cascade]
Ref: dose_event.medication_id > medication.id [delete: cascade]
Ref: dose_event.profile_id > user_profile.id [delete: cascade]
Ref: reminder_alarm.dose_event_id > dose_event.id [delete: cascade]
Ref: app_settings.active_profile_id > user_profile.id [delete: set null]

Ref: caregiver_link.patient_profile_id > user_profile.id [delete: cascade]
Ref: medication_inventory.medication_id > medication.id [delete: cascade]
Ref: inventory_movement.inventory_id > medication_inventory.id [delete: cascade]
Ref: inventory_movement.dose_event_id > dose_event.id [delete: set null]
Ref: medication_code.medication_id > medication.id [delete: cascade]

// ── Agrupación visual ───────────────────────────────────

TableGroup MVP {
  user_profile
  medication
  schedule
  schedule_time
  schedule_day_of_week
  dose_event
  reminder_alarm
  app_settings
}

TableGroup Premium_Fase_2 {
  caregiver_link
  medication_inventory
  inventory_movement
  medication_code
  drug_interaction
  subscription
}
```

---

## 11. Pendiente de definir

- **Tomas ya pasadas al registrar un medicamento a media jornada:** si un medicamento se registra a las 9:41 con primera toma a las 7:00 am, no está definido si la toma de las 7:00 de ese día se genera (y vence de inmediato a `MISSED`, bajando la adherencia sin que el usuario haya fallado) o si la generación empieza en la siguiente hora futura. Mismo pendiente en `002-medication-registration-ui.md`, sección 9.
- **Horizonte de generación de `dose_event`:** cuántos días hacia adelante materializar por adelantado (ej. 7 vs. 30 días) y qué proceso (WorkManager periódico) lo ejecuta y lo extiende — el mismo job también corre, como respaldo, el barrido de vencimiento (`PENDING`/`SNOOZED` → `MISSED`) de la sección 3.6.
- **Retención/purga del historial:** si `dose_event` crece indefinidamente o se define una política de archivado/purga a largo plazo, especialmente relevante una vez que exista sincronización remota.
- **Zona horaria y cambio de dispositivo:** cómo se recalcula `scheduled_date` si el usuario viaja o cambia la zona horaria del sistema entre la creación de una toma futura y su fecha real.
- **Accesibilidad e idioma por dispositivo o por cuenta:** `006-settings-ui.md` (sección 11) deja abierto si `app_settings` (incluido `app_language`) debería sincronizarse a la nube o quedarse local por dispositivo; hoy el diseño la trata como local pura (sin campos de sincronización).
- **Reactivación de un medicamento archivado:** `004-medication-detail-edit-ui.md` (sección 9) no define si al reactivar se regenera un `schedule` limpio o se reutiliza el existente con nuevas fechas.
- **Perfil "sin cuidador todavía":** el estado vacío del modo cuidador (`005-empty-state-onboarding-ui.md`, sección 7) no tiene aún una tabla o campo que distinga "nunca vinculó a nadie" de "vinculó y luego desvinculó a todos" — hoy ambos casos se leen igual (`caregiver_link` sin filas `ACTIVE`).
