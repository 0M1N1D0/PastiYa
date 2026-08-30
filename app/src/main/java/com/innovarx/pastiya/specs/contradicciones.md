# PastiYa — Contradicciones e inconsistencias entre documentos de `/specs`

Auditoría de coherencia de los 12 documentos de `global-specs/` y `screens-designs specs/`, hecha antes de implementar la base de datos Room. Cada hallazgo indica los documentos en conflicto y la corrección propuesta. Mientras no se resuelvan los puntos restantes de la sección A (**A4–A7**; A1, A2 y A3 ya están resueltos, ver más abajo), el esquema de `004-database-design.md` no debe implementarse tal cual está escrito.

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

### A4 · `SNOOZED` no tiene salida — PARCIALMENTE RESUELTO

El esquema tiene `status = SNOOZED`, `snoozed_until` y `snooze_count`, pero **ningún documento definía la máquina de estados**: cuando llega `snoozed_until` y el usuario sigue sin responder, ¿vuelve a `PENDING`? ¿se queda `SNOOZED` para siempre? ¿hay un tope de `snooze_count`? `003-adherence-history-ui.md` §8 preguntaba la consecuencia ("un día con solo tomas pospuestas, ¿es parcial u omitido?") sin resolver la causa.

Sin esto no se podía escribir la consulta de "próxima toma pendiente" del Home (§8 de la BD filtraba por `status = 'PENDING'`, que **excluía una toma pospuesta cuyo tiempo ya venció** — el usuario dejaba de ver el recordatorio).

**Resuelto por A3 (2026-08-30):** la regla de vencimiento de `004-database-design.md` §3.6 le da salida a `SNOOZED`: al llegar `snoozed_until + DOSE_GRACE_MINUTES`, pasa a `MISSED` igual que un `PENDING` vencido (no vuelve a `PENDING`). La consulta de "próxima toma" de §8 ya se corrigió para filtrar por vigencia (`status IN ('PENDING','SNOOZED') AND :now < deadline`) en vez de `status = 'PENDING'` a secas. **Sigue abierto** únicamente el tope de `snooze_count` (¿existe un máximo de veces que se puede posponer la misma toma?, ¿qué pasa al alcanzarlo?) — ningún documento lo define todavía.

### A5 · Niveles de tamaño de fuente: 2, 3 o 4 — tres documentos, tres respuestas

| Documento | Cuántos |
|---|---|
| `003-design.md` §5.1 y §5.2 | **2** escalas: "Modo estándar" y "Modo adulto mayor" (1.3x). No existe una tercera. |
| `004-database-design.md` §5.8 | **3**: enum `FontSizeLevel` = `NORMAL`, `LARGE`, `EXTRA_LARGE`. |
| `006-settings-ui.md` §3.1 | "**3 a 4** niveles" — y su §11 lo deja pendiente ("3 vs. 4"). |

El enum ya está escrito con 3 valores pero el sistema de diseño solo tiene tokens tipográficos para 2.

**Corregir:** decidir el número y alinear los tres. Si son 3, `003-design.md` necesita una tercera columna de escala; si son 2, el enum baja a `NORMAL` / `LARGE`.

### A6 · `sync_status`: el doc de BD se contradice a sí mismo

`004-database-design.md` §7 (prosa): default `PENDING_SYNC`. El DBML de §10: `sync_status [not null, default: 'SYNCED']` en las 6 tablas sincronizables.

**Corregir:** dejar **`PENDING_SYNC`** (cuando exista sincronización, los registros creados antes deben subirse; `SYNCED` los marcaría como ya enviados y se perderían) y actualizar el bloque DBML.

### A7 · Las tomas PRN nacen `TAKEN`, pero eso no está escrito

`004-database-design.md` §5.6 dice que en tomas PRN `scheduled_at` "se fija igual al momento en que el usuario la registró manualmente", y `002-medication-registration-ui.md` §4.3 dice que PRN no genera recordatorios. Se deduce que **una toma PRN nunca pasa por `PENDING`: se crea directamente `TAKEN`** — pero ningún documento lo afirma, y eso cambia el conteo del día (A3): un día con solo un PRN tomado, ¿es "Completo"?

**Ya declarado por A3 (2026-08-30):** `002-medication-registration-ui.md` §4.3 ahora afirma explícitamente que una toma PRN nace `TAKEN` y nunca puede vencer (`004-database-design.md` §3.6), porque no tiene `scheduled_at` programado contra el cual medir la gracia. **Sigue pendiente** la segunda mitad: cómo cuentan las PRN en la agregación diaria de §8 (un día con solo un PRN tomado y ningún medicamento programado, ¿es "Completo", o necesita su propia categoría al no haber "total programado" contra qué medirlo?).

---

## B. Bloqueantes para la UI, no para el esquema

### B1 · "Alto contraste" es un interruptor sin nada que encender

`006-settings-ui.md` §3.2 y la columna `app_settings.high_contrast_enabled` lo dan por hecho, pero **`003-design.md` no define ninguna paleta de alto contraste** — solo una mención suelta en §2.1 (`primario-900`: "texto de máximo énfasis / modo alto contraste") y un "usar las combinaciones AAA" en §5.2. Eso no es un set de tokens, y §11 del design ni siquiera lo lista como pendiente.

**Corregir:** agregar a `003-design.md` una sección de tokens de alto contraste, o listarlo como pendiente explícito.

### B2 · Al calendario le faltan dos colores — RESUELTO

`003-design.md` §3 definía los estados **por toma** (Tomado / Omitido / Pospuesto / Pendiente), pero el calendario de `003-adherence-history-ui.md` §4.2 necesita estados **por día**: Completo / **Parcial** / Omitido / **Sin datos**. "Parcial" y "Sin datos" no tenían token asignado en ninguna parte, y "Parcial" era justamente el que más necesitaba distinguirse.

**Resuelto como efecto lateral de A3 (2026-08-30):** no era posible pintar el nuevo estado "En curso" sin decidir también Parcial y Sin datos, así que los tres quedaron definidos juntos en la nueva sección 3.1 de `003-design.md`, con sus tokens de color e ícono.

### B3 · Hay sesión que cerrar sin sistema de cuentas

`006-settings-ui.md` §4 pide "Correo o método de acceso vinculado a la cuenta" y "Opción de cerrar sesión". Pero `002-arquitectura.md` §6 dice que **el MVP no requiere backend**, `008-onboarding-ui.md` §6 declara la autenticación fuera de alcance, y `user_profile` no tiene email, credenciales ni sesión. No hay de qué cerrar sesión.

**Corregir:** sacar correo y cerrar-sesión del MVP de Ajustes (o declarar auth dentro del MVP y modelarla, que es una decisión mucho mayor).

### B4 · El modo cuidador es Premium pero se especifica como si fuera MVP

`001-PastiYa_Especificaciones.md` §3.2 lo clasifica como Premium. Pero `003-adherence-history-ui.md` §6, `006-settings-ui.md` §5 y `007-navigation-ui.md` §6 lo especifican en detalle **sin marcarlo como Fase 2** — al punto de definir la persistencia del perfil activo entre pestañas. Un implementador que lea solo esos tres lo construiría.

`004-database-design.md` es el único coherente al respecto (marca `caregiver_link` como Fase 2), aunque sí adelanta `app_settings.active_profile_id` y `user_profile.is_primary` al MVP — lo cual está bien, pero conviene decir en el doc **por qué** esas dos columnas sí entran y la tabla no.

**Corregir:** marcar esas tres secciones con un encabezado explícito `[Fase 2 · Premium]`.

---

## C. Referencias cruzadas rotas (corrección mecánica, en bloque)

1. **`006-settings-ui.md` cita un documento que no existe.** Dos veces (§1 encabezado y §5) referencia *"documento 001-navigation-mvp"*; el archivo real es `007-navigation-ui.md`. `007` §1 ya nota el problema (*"006 hace referencia a un 'documento 001-navigation-mvp' que hasta ahora no existía formalmente"*) pero **nunca se corrigió 006**. Además ambos números de sección están mal: la barra de navegación es §3 de `007` (no §6) y el selector de perfil es §6 (no §5).

2. **`001-home-page-ui.md` tiene la numeración rota y contaminó a los demás.** Su sección `## 4. Zona scrolleable` contiene subsecciones numeradas `### 3.1` y `### 3.2`. Como consecuencia, el resto del corpus cita **las dos numeraciones para la misma sección**: `003` §1 dice "secciones 4.1 y 6", `003` §2 dice "sección 3.1", `005` §2.3 dice "sección 4.1", `007` §3 dice "sección 4.2". Renumerar a 4.1/4.2 en el origen es lo que menos ediciones arrastra — la mayoría de las citas externas ya usan esa forma.

3. **`002-arquitectura.md` §7.1 usa el paquete equivocado:** el árbol dice `com.pastiya.app/`, pero el `namespace` real del proyecto es `com.innovarx.pastiya`.

4. **`002-arquitectura.md` §7.1 no tiene dónde poner dos entidades del MVP:** su lista de features (`feature_medications`, `feature_reminders`, `feature_adherence_history`, `feature_caregiver_mode`) no contempla `user_profile` ni `app_settings`, que sí son MVP. Agregar `feature_profile` y `feature_settings` al árbol.

5. **`004-database-design.md` §1 "Se deriva de"** lista los screen specs 003–008 pero omite `001-home-page-ui.md` y `002-medication-registration-ui.md`, que sí cita después (§5.2, §5.6, §8).

---

## D. Menores (anotar, no bloquean)

- **`reminder_repeat_minutes` (default 5) es mayor que `DOSE_GRACE_MINUTES` (1, fijado por A3).** La ventana en la que la notificación de una toma puede repetirse es `[scheduled_at, scheduled_at + 1 min]`; con el default actual, la repetición nunca alcanza a dispararse antes de que la toma se marque `MISSED`, aunque la toma siga siendo confirmable después. No bloquea nada (la funcionalidad de fondo — confirmar tarde — sigue intacta), pero conviene bajar el default de `reminder_repeat_minutes` a menos de 1 minuto o revisar si tiene sentido que la repetición y la gracia de vencimiento sean independientes. Documentado en `004-database-design.md` §3.6 y `006-settings-ui.md` §6.
- **`reminder_alarm.repeat_interval_minutes` duplica `app_settings.reminder_repeat_minutes`.** No se dice cuál gana. Sugerencia: la de `app_settings` es el default y la de la alarma es la copia congelada al programarla.
- **"TypeConverter genérico para todos los enums" (`004-database-design.md` §9) no es expresable en Room** — no admite converters genéricos, exige métodos concretos por tipo. La intención se cumple con una sola clase `Converters` con un par de métodos por enum; conviene reformular la frase para que no se lea como un requisito imposible.
- **`dose_event.profile_id` está denormalizado** sin decir si un medicamento puede cambiar de perfil (si pudiera, habría que actualizar N filas de historial). Fijar "un medicamento no cambia de perfil".
- **La unidad de dosis depende de la forma** (`002-medication-registration-ui.md` §3), pero el mapeo concreto `MedicationForm → DoseUnit[]` no está en ningún documento; `004-database-design.md` §5.2 solo dice "validado en la capa de dominio".
- **El contrato de la notificación no existe:** `001-PastiYa_Especificaciones.md` §2.4 exige botones de acción desde la notificación, `007` §9 y §10 dicen que no está definido a qué pantalla lleva. Afecta a qué guarda `reminder_alarm`.
- **`005-empty-state-onboarding-ui.md` §7** pregunta cómo distinguir "nunca registró nada" de "registró y borró todo"; con `CASCADE` el esquema no puede distinguirlos (confirmado como consecuencia esperada de la decisión de A2 — eliminar es total e irreversible — no como bug; sigue pendiente un campo adicional para distinguir ambos casos si se decide que hace falta).
