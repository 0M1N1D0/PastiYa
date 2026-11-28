# PastiYa — Contradicciones e inconsistencias entre documentos de `/specs`

Auditoría de coherencia de los 12 documentos de `global-specs/` y `screens-designs specs/`, hecha antes de implementar la base de datos Room. Cada hallazgo indica los documentos en conflicto y la corrección propuesta. **Todos los hallazgos (secciones A, B, C y D) están resueltos.** La sección D se cerró el 2026-11-28. Los siete puntos de la sección A (bloqueantes para el esquema) se cerraron el 2026-11-21 con A4 y A5, así que `004-database-design.md` ya se implementó en Room tal cual está escrito (código en `core/`, `feature_profile/`, `feature_medications/`, `feature_reminders/` y `feature_settings/`, solo las entidades del MVP; las Premium de la sección 6 siguen sin construirse, como indica el propio documento).

---

## A. Bloqueantes para el esquema de base de datos

### A1 · El historial: ¿congelado o vivo? — RESUELTO

| Documento | Qué dice |
|---|---|
| `004-medication-detail-edit-ui.md` §6 | "El **historial ya registrado no se modifica** — las tomas pasadas conservan el horario y estado con el que fueron registradas originalmente." |
| `004-database-design.md` §3.2 | `dose_event` no snapshotea nada; corregir el medicamento actualiza todo su historial. Y lo admite: *"Se aparta deliberadamente de lo sugerido en `004-medication-detail-edit-ui.md` (sección 6)"*. |
| `003-adherence-history-ui.md` §8 | Sigue listándolo como **pendiente**, aunque ya fue decidido. |

El doc de BD sabe que contradice al de pantalla, pero el de pantalla nunca se actualizó. Y hay un matiz que ninguno de los dos redacta bien: **la BD sí congela la hora** (`dose_event.scheduled_at` es un valor materializado, no se recalcula al editar el horario) y **no congela nombre/forma/dosis**. Así que la frase de §6 es mitad verdadera y mitad falsa.

**Decisión (2026-08-28):** confirmado por el usuario — un medicamento ya registrado es totalmente editable (nombre, forma, dosis, foto, notas, horario, fechas de tratamiento); lo único que no se puede tocar son `created_at`/`updated_at`, metadatos internos de auditoría. Al editar, la hora y el estado de una toma ya ocurrida no cambian; el nombre/forma/dosis mostrados en el historial son siempre los actuales del medicamento; solo se regeneran las tomas futuras aún pendientes (y sus recordatorios) cuando cambia el horario o las fechas de tratamiento. Documentos alineados: `004-medication-detail-edit-ui.md` (§5, §5.1, §6), `004-database-design.md` (§3.2–§3.5, §5.2, §5.6), `003-adherence-history-ui.md` (§5, §8), `001-PastiYa_Especificaciones.md` (§2.1).

### A2 · "Eliminar … y opcionalmente su historial" es imposible — RESUELTO

`004-medication-detail-edit-ui.md` §7 ofrece: *"Eliminar definitivamente: borra el medicamento y, **opcionalmente**, su historial asociado"*. Su §9 vuelve a listarlo como pendiente.

Eso no se puede construir sobre el esquema: la FK es `ON DELETE CASCADE`, y por A1 un `dose_event` huérfano no tendría nombre ni dosis que mostrar — quedaría una fila ilegible en el calendario. `004-database-design.md` §3.2 ya resolvió el caso: eliminar cascadea, **archivar** es la vía que preserva historial.

**Decisión (2026-08-28):** confirmado por el usuario — un registro creado se puede eliminar por completo (para el caso de un alta hecha por error), sin opción de conservar parte del historial; Archivar sigue existiendo aparte, para un tratamiento que simplemente terminó. Se quitó "opcionalmente" de §7 de `004-medication-detail-edit-ui.md`, se cerró el pendiente correspondiente en §9, y `004-database-design.md` (§3.5) documenta el borrado en cascada como comportamiento único e irreversible.

### A3 · El día en curso se pintaría como "Omitido" — RESUELTO

| Documento | Regla |
|---|---|
| `003-adherence-history-ui.md` §4.2 | Omitido = "ninguna toma del día fue confirmada". Sin datos = "días **futuros** o sin medicamentos programados". |
| `004-database-design.md` §8 | "todas `TAKEN` → Completo; mezcla → Parcial; **ninguna `TAKEN` → Omitido**". |

Hoy a las 8:00 am, con 5 tomas todas en `PENDING`, ninguna es `TAKEN` → **ambas reglas pintaban el día de hoy de rojo como "Omitido"**. El día en curso no estaba cubierto por ninguna de las cuatro categorías: "futuro" no lo alcanzaba y "omitido" lo calumniaba.

Faltaba además la regla inversa: un día pasado con tomas que quedaron en `PENDING` para siempre (nadie las atendió). Ningún documento definía un proceso que venciera un `PENDING`, así que esas filas se habrían quedado `PENDING` indefinidamente y el día pasado se habría leído igual que el día en curso.

**Decisión (2026-08-30):** confirmado por el usuario — una toma sin respuesta vence **1 minuto** después de su hora (`scheduled_at`, o `snoozed_until` si estaba pospuesta) y se materializa como un nuevo estado, `MISSED` (distinto de `SKIPPED`, que es el usuario pulsando "Omitido"); sigue siendo actuable después de vencer. La gracia es una constante de dominio (`DOSE_GRACE_MINUTES = 1`), no una opción de Ajustes. El día actual se pinta **"En curso"** mientras tenga al menos una toma vigente (no vencida); resueltas todas, toma de inmediato su estado final sin esperar a medianoche — con lo que un día pasado nunca puede quedar "en curso" indefinidamente, cerrando también la regla inversa. Documentos alineados: `004-database-design.md` (§3.6 nueva, §5.6, §5.7, §8, §10 DBML, §11), `003-adherence-history-ui.md` (§4.2, §5, §8), `003-design.md` (§3, §3.1 nueva), `001-home-page-ui.md` (§1, §3, §3.2), `001-PastiYa_Especificaciones.md` (§2.4, §2.5), `002-medication-registration-ui.md` (§4.3), `004-medication-detail-edit-ui.md` (§6), `006-settings-ui.md` (§6).

### A4 · `SNOOZED` no tiene salida — RESUELTO

El esquema tiene `status = SNOOZED`, `snoozed_until` y `snooze_count`, pero **ningún documento definía la máquina de estados**: cuando llega `snoozed_until` y el usuario sigue sin responder, ¿vuelve a `PENDING`? ¿se queda `SNOOZED` para siempre? ¿hay un tope de `snooze_count`? `003-adherence-history-ui.md` §8 preguntaba la consecuencia ("un día con solo tomas pospuestas, ¿es parcial u omitido?") sin resolver la causa.

Sin esto no se podía escribir la consulta de "próxima toma pendiente" del Home (§8 de la BD filtraba por `status = 'PENDING'`, que **excluía una toma pospuesta cuyo tiempo ya venció** — el usuario dejaba de ver el recordatorio).

**Resuelto por A3 (2026-08-30):** la regla de vencimiento de `004-database-design.md` §3.6 le da salida a `SNOOZED`: al llegar `snoozed_until + DOSE_GRACE_MINUTES`, pasa a `MISSED` igual que un `PENDING` vencido (no vuelve a `PENDING`). La consulta de "próxima toma" de §8 ya se corrigió para filtrar por vigencia (`status IN ('PENDING','SNOOZED') AND :now < deadline`) en vez de `status = 'PENDING'` a secas.

**Decisión (2026-11-21):** confirmado por el usuario — el tope de `snooze_count` es **3**. Al llegar a ese tope, el botón "Pospuesto" deja de ofrecerse (solo quedan "Tomado"/"Omitido"); si tampoco se responde, esa toma vence por la misma regla de A3 y pasa a `MISSED`, sin ningún estado ni comportamiento especial adicional al alcanzar el tope. Documentos alineados: `004-database-design.md` (§3.6 nueva constante `MAX_SNOOZE_COUNT`, §5.6), `001-home-page-ui.md` (§3).

### A5 · Niveles de tamaño de fuente: 2, 3 o 4 — tres documentos, tres respuestas — RESUELTO

| Documento | Cuántos |
|---|---|
| `003-design.md` §5.1 y §5.2 | **2** escalas: "Modo estándar" y "Modo adulto mayor" (1.3x). No existe una tercera. |
| `004-database-design.md` §5.8 | **3**: enum `FontSizeLevel` = `NORMAL`, `LARGE`, `EXTRA_LARGE`. |
| `006-settings-ui.md` §3.1 | "**3 a 4** niveles" — y su §11 lo deja pendiente ("3 vs. 4"). |

El enum ya está escrito con 3 valores pero el sistema de diseño solo tiene tokens tipográficos para 2.

**Decisión (2026-11-21):** confirmado por el usuario — son **2 niveles**: "Normal" y "Adulto mayor" (la escala 1.3x ya definida en `003-design.md`, secciones 5.1 y 5.2). El enum `FontSizeLevel` baja a `NORMAL` / `LARGE`, y el selector de `006-settings-ui.md` §3.1 pasa de "3 a 4 niveles" a estas 2 opciones fijas; se quita el pendiente correspondiente de su §11. Documentos alineados: `004-database-design.md` (§5.8, §10 DBML), `006-settings-ui.md` (§3.1, §11).

### A6 · `sync_status`: el doc de BD se contradice a sí mismo — RESUELTO

`004-database-design.md` §7 (prosa): default `PENDING_SYNC`. El DBML de §10: `sync_status [not null, default: 'SYNCED']` en las 6 tablas sincronizables.

**Decisión (2026-09-03):** el default correcto es **`PENDING_SYNC`** (cuando exista sincronización, los registros creados antes deben subirse; `SYNCED` los marcaría como ya enviados y se perderían). Corregidas las 6 líneas del bloque DBML de §10 (`user_profile`, `medication`, `schedule`, `schedule_time`, `schedule_day_of_week`, `dose_event`) para que coincidan con la prosa de §7.

### A7 · Las tomas PRN nacen `TAKEN`, pero eso no está escrito — RESUELTO

`004-database-design.md` §5.6 dice que en tomas PRN `scheduled_at` "se fija igual al momento en que el usuario la registró manualmente", y `002-medication-registration-ui.md` §4.3 dice que PRN no genera recordatorios. Se deduce que **una toma PRN nunca pasa por `PENDING`: se crea directamente `TAKEN`** — pero ningún documento lo afirma, y eso cambia el conteo del día (A3): un día con solo un PRN tomado, ¿es "Completo"?

**Ya declarado por A3 (2026-08-30):** `002-medication-registration-ui.md` §4.3 ahora afirma explícitamente que una toma PRN nace `TAKEN` y nunca puede vencer (`004-database-design.md` §3.6), porque no tiene `scheduled_at` programado contra el cual medir la gracia.

**Decisión (2026-09-03):** las tomas PRN quedan excluidas de toda agregación diaria de estado/progreso (`004-database-design.md` §3.7 nueva, §8 filas de Home y calendario): las consultas filtran `source != 'PRN_MANUAL'`, así que una PRN nunca suma al `total` ni al `TAKEN` con que se calcula Completo/Parcial/Omitido/Sin datos. Esto ya estaba implícito en `003-adherence-history-ui.md` §4.2 ("todas las tomas **programadas**"), que ahora lo dice explícitamente. Consecuencia: un día con solo un PRN tomado y ningún medicamento programado cae en **Sin datos** (no requiere una sexta categoría). Las PRN siguen visibles, sin filtrar, en las listas de detalle (Home, detalle del día). Documentos alineados: `004-database-design.md` (§3.7, §8), `003-adherence-history-ui.md` (§4.2).

---

## B. Bloqueantes para la UI, no para el esquema

### B1 · "Alto contraste" es un interruptor sin nada que encender — RESUELTO

`006-settings-ui.md` §3.2 y la columna `app_settings.high_contrast_enabled` lo dan por hecho, pero **`003-design.md` no define ninguna paleta de alto contraste** — solo una mención suelta en §2.1 (`primario-900`: "texto de máximo énfasis / modo alto contraste") y un "usar las combinaciones AAA" en §5.2. Eso no es un set de tokens, y §11 del design ni siquiera lo lista como pendiente.

**Decisión (2026-09-03):** no se creó una paleta paralela — el modo reutiliza los fondos ya definidos en §2 y fuerza dos cambios: todo texto pasa a negro puro (`#000000`) sobre fondos claros / blanco puro sobre fondos sólidos oscuros (reemplazando los tonos "-700-texto" y el escalón `neutro-700`/`neutro-500`), y los botones de fondo sólido usan `primario-900` en vez de `primario-600`. De paso se detectó que el contraste real de los chips (fondo `-100`, no `-50` como medía la tabla de §4) era peor de lo documentado: `menta-700-texto` sobre `menta-100` da 4.78:1 y `ambar-700-texto` sobre `ambar-100` da 4.60:1, apenas AA. Todas las combinaciones en alto contraste quedan verificadas en AAA (15:1–19:1). La distinción entre chips, al perder el matiz de color del texto, se preserva con el ícono de cada estado (ya obligatorio) más un borde sólido de 2dp en el tono `-500` correspondiente. Documentos alineados: `003-design.md` (nueva §4.1), `006-settings-ui.md` (§3.2).

### B2 · Al calendario le faltan dos colores — RESUELTO

`003-design.md` §3 definía los estados **por toma** (Tomado / Omitido / Pospuesto / Pendiente), pero el calendario de `003-adherence-history-ui.md` §4.2 necesita estados **por día**: Completo / **Parcial** / Omitido / **Sin datos**. "Parcial" y "Sin datos" no tenían token asignado en ninguna parte, y "Parcial" era justamente el que más necesitaba distinguirse.

**Resuelto como efecto lateral de A3 (2026-08-30):** no era posible pintar el nuevo estado "En curso" sin decidir también Parcial y Sin datos, así que los tres quedaron definidos juntos en la nueva sección 3.1 de `003-design.md`, con sus tokens de color e ícono.

### B3 · Hay sesión que cerrar sin sistema de cuentas — RESUELTO

`006-settings-ui.md` §4 pedía "Correo o método de acceso vinculado a la cuenta" y "Opción de cerrar sesión". Pero `002-arquitectura.md` §6 dice que **el MVP no requiere backend**, `008-onboarding-ui.md` §6 declara la autenticación fuera de alcance, y `user_profile` no tiene email, credenciales ni sesión. No hay de qué cerrar sesión.

**Decisión (2026-09-03):** se quitaron ambos ítems de `006-settings-ui.md` §4 — la sección "Cuenta y perfil" del MVP queda solo con nombre y foto, que sí tienen respaldo en `user_profile`. Se agregó una nota explicando por qué (sin backend ni credenciales, no hay sesión que cerrar) y que correo/cerrar-sesión solo entrarían si el modo cuidador (Premium, Fase 2) introduce cuentas con backend. También se quitó "cerrar sesión" del ejemplo de acción destructiva en §9. Documentos alineados: `006-settings-ui.md` (§4, §9).

### B4 · El modo cuidador es Premium pero se especifica como si fuera MVP — RESUELTO

`001-PastiYa_Especificaciones.md` §3.2 lo clasifica como Premium. Pero `003-adherence-history-ui.md` §6, `006-settings-ui.md` §5 y `007-navigation-ui.md` §6 lo especificaban en detalle **sin marcarlo como Fase 2** — al punto de definir la persistencia del perfil activo entre pestañas. Un implementador que leyera solo esos tres lo construiría.

`004-database-design.md` era el único coherente al respecto (marca `caregiver_link` como Fase 2), aunque sí adelanta `app_settings.active_profile_id` y `user_profile.is_primary` al MVP — lo cual está bien, pero convenía decir en el doc **por qué** esas dos columnas sí entran y la tabla no.

**Decisión (2026-09-03):** las tres secciones llevan ahora el encabezado explícito `` `[Fase 2 · Premium]` `` más una nota aclarando que se especifican por adelantado (para que el MVP no requiera rediseño cuando el modo cuidador se active), no porque se construyan en el MVP. `004-database-design.md` (§5.1) explica por qué `is_primary` y `active_profile_id` sí son MVP: son metadatos puramente locales (no dependen del backend), a diferencia de `caregiver_link` (§6.1), que sí requiere sincronizar con la cuenta de otro usuario en otro dispositivo. Documentos alineados: `003-adherence-history-ui.md` (§6), `006-settings-ui.md` (§5), `007-navigation-ui.md` (§6), `004-database-design.md` (§5.1).

---

## C. Referencias cruzadas rotas (corrección mecánica, en bloque)

1. **`006-settings-ui.md` citaba dos veces un documento que no existe, y en ambos casos también con el número de sección equivocado — RESUELTO.** `007-navigation-ui.md` existe y es el documento correcto, pero nunca se le había puesto ese nombre dentro de `006` — quedó como un nombre provisorio ("001-navigation-mvp") que nunca se formalizó ni se reemplazó:

   - `006` §1 (encabezado) decía: *"accesible desde el ítem 'Más' de la barra de navegación (documento **001-navigation-mvp, sección 6**)"*. La barra de navegación está descrita en `007-navigation-ui.md`, pero en su **sección 3**, no la 6.
   - `006` §5 decía: *"el selector fijo en Home e Historial, según el documento **001-navigation-mvp, sección 5**"*. El selector de perfil está en `007-navigation-ui.md`, pero en su **sección 6**, no la 5.

   Es decir: mismo documento fantasma citado dos veces, con dos números de sección distintos, y los dos números cruzados con el contenido real de `007` (6↔3 y 5↔6). `007` §1 ya señalaba el síntoma (*"006 hace referencia a un 'documento 001-navigation-mvp' que hasta ahora no existía formalmente"*) pero nunca se había corregido `006`.

   **Corregido:** en `006-settings-ui.md`, ambas menciones de "documento 001-navigation-mvp" pasan a "`007-navigation-ui.md`", con los números de sección arreglados: §1 → sección 3 (barra de navegación), §5 → sección 6 (selector de perfil).

2. **`001-home-page-ui.md` tenía la numeración rota y contaminó a los demás — RESUELTO.** Su sección `## 4. Zona scrolleable` contenía subsecciones numeradas `### 3.1` y `### 3.2` (arrastre de una renumeración anterior de la sección padre, de `3` a `4`, que no se propagó a las hijas). Como consecuencia, el resto del corpus citaba **las dos numeraciones para la misma sección**: la mayoría ya usaba la forma correcta (`4.1`/`4.2` — `003` §1 "secciones 4.1 y 6", `003` §4.2, `005` §2.3, `007` §3 y §8), pero `003` §2 seguía citando "sección 3.1".

   **Corregido:** en `001-home-page-ui.md`, `### 3.1 Indicador de adherencia` → `### 4.1`, `### 3.2 Lista de medicamentos tomados` → `### 4.2` (incluida una autorreferencia interna en §3 que decía "sección 3.2"). En `003-adherence-history-ui.md` §2, "sección 3.1 del documento de Home" → "sección 4.1".

3. **`002-arquitectura.md` §7.1 usaba el paquete equivocado — RESUELTO.** El árbol decía `com.pastiya.app/`; se corrigió a `com.innovarx.pastiya`, el `namespace` real del proyecto.

4. **`002-arquitectura.md` §7.1 no tenía dónde poner dos entidades del MVP — RESUELTO.** Su lista de features (`feature_medications`, `feature_reminders`, `feature_adherence_history`, `feature_caregiver_mode`) no contemplaba `user_profile` ni `app_settings`, que sí son MVP. Se agregaron `feature_profile` y `feature_settings` al árbol, entre `feature_adherence_history` y `feature_caregiver_mode` (Premium).

5. **`004-database-design.md` §1 "Se deriva de" — RESUELTO.** Listaba los screen specs 003–008 pero omitía `001-home-page-ui.md` y `002-medication-registration-ui.md`, que sí cita después (§5.2, §5.6, §8). Se agregaron ambos a la lista.

---

## D. Menores (no bloqueaban) — RESUELTAS (2026-11-28)

### D1 · `reminder_repeat_minutes` (5) mayor que `DOSE_GRACE_MINUTES` (1) — RESUELTO

La repetición se apagaba en el `deadline`, así que con el default de 5 minutos la notificación nunca llegaba a repetirse. Eso contradecía `001-PastiYa_Especificaciones.md` §2.3 ("repetirse hasta que el usuario responda").

**Decisión:** confirmado por el usuario, el default se queda en **5**. Vencimiento y repetición pasan a ser independientes: la notificación sigue repitiéndose aunque la toma ya esté `MISSED`. Se detiene cuando ocurre lo primero de esto: el usuario responde, llega la siguiente toma del mismo medicamento o termina el día local de la toma. Documentos alineados: `004-database-design.md` (§3.6, §5.7, §5.8, DBML), `006-settings-ui.md` (§6), `001-PastiYa_Especificaciones.md` (§2.3); código: `ReminderAlarmEntity.kt`.

### D2 · `reminder_alarm.repeat_interval_minutes` duplica `app_settings.reminder_repeat_minutes` — RESUELTO

**Decisión:** `app_settings.reminder_repeat_minutes` es la preferencia del usuario y el default. `reminder_alarm.repeat_interval_minutes` es la copia congelada que se toma al programar cada alarma. Un cambio en Ajustes aplica a las alarmas que se programen desde ese momento. Documentos alineados: `004-database-design.md` (§5.7, §5.8), `006-settings-ui.md` (§6).

### D3 · "TypeConverter genérico" no es expresable en Room — RESUELTO

Se reformuló `004-database-design.md` §9 para que describa lo que ya está implementado: una sola clase `Converters` con un par de métodos por enum, que persiste cada enum como `TEXT` con su nombre. También se corrigió la misma frase en `CLAUDE.md`.

### D4 · ¿Un medicamento puede cambiar de perfil? — RESUELTO

**Decisión:** no. `medication.profile_id` es inmutable, lo que mantiene válida la copia denormalizada `dose_event.profile_id`. Un medicamento registrado en el perfil equivocado se elimina y se vuelve a registrar. Esto precisa la decisión de A1 ("todo es editable salvo `created_at`/`updated_at`"): el perfil dueño tampoco es editable, pero nunca fue un campo del formulario. Documentos alineados: `004-database-design.md` (§5.2, §5.6, DBML), `004-medication-detail-edit-ui.md` (§5.1); código: `MedicationEntity.kt`.

### D5 · Falta el mapeo `MedicationForm → DoseUnit[]` — RESUELTO

**Decisión:** `PILL` → tabletas, cápsulas, mg (cápsulas se agregó el 2026-11-28 para alinearse con la referencia visual del Home, `referencias/referencia-homepage.png`) · `SYRUP` → ml · `INJECTION` → ml, unidades · `DROPS` → gotas, ml · `OTHER` → cualquier unidad. La primera unidad de cada lista es el default. Documentos alineados: `004-database-design.md` (§5.2), `002-medication-registration-ui.md` (§3); código: `MedicationForm.allowedDoseUnits` / `defaultDoseUnit` / `allows()`.

### D6 · No existía el contrato de la notificación — RESUELTO

**Decisión:**
- La notificación muestra nombre, dosis y hora, leídos en vivo, sin snapshot (igual que A1).
- Ofrece las acciones Tomado / Omitido / Pospuesto. "Pospuesto" no aparece si la toma ya llegó al tope de 3 (A4) ni si ya está `MISSED`.
- Tocar el cuerpo de la notificación abre Inicio.
- `reminder_alarm` solo guarda el enlace a la toma y los tiempos de disparo.

Documentos alineados: `004-database-design.md` (§5.7), `001-PastiYa_Especificaciones.md` (§2.4), `007-navigation-ui.md` (§9, §10).

### D7 · Distinguir "nunca registró nada" de "registró y borró todo" — RESUELTO

**Decisión:** no se distingue y no se agrega ningún campo al esquema. Ambos casos muestran el mismo estado vacío. Eliminar es total e irreversible y está pensado para altas hechas por error (A2), así que volver al punto de partida es el resultado esperado. Documento alineado: `005-empty-state-onboarding-ui.md` (§7). El caso parecido del modo cuidador (§11 de `004-database-design.md`) es Fase 2 y sigue abierto ahí, fuera de esta auditoría.
