# PastiYa — UI de Estado Vacío (Usuario Nuevo)

Guía de referencia para el estado en que se encuentra un usuario que aún no ha registrado ningún medicamento. Este caso queda explícitamente pendiente en el documento de Home (sección 7: "Estado vacío de la lista de medicamentos — usuario nuevo sin historial").

---

## 1. Objetivo de este documento

Definir qué ve el usuario en cada una de las pantallas ya documentadas (Home, Historial) cuando todavía no tiene ningún medicamento registrado, y cómo se le guía hacia el primer registro. No es una pantalla nueva en sí misma, sino una **variante de las pantallas existentes** que se activa cuando la base de datos local de medicamentos está vacía.

**Por qué merece su propio documento y no una nota al margen:** el estado vacío es, en la práctica, la primera experiencia real de cualquier usuario nuevo — antes de tener algo que consultar, todos pasan por aquí. Una pantalla vacía sin dirección clara puede hacer que el usuario no sepa qué hacer a continuación, especialmente considerando que parte del público objetivo (adultos mayores) tiene menor tolerancia a la ambigüedad en interfaces nuevas.

---

## 2. Estado vacío en el Home

Reemplaza el contenido normal de la zona fija y la zona scrolleable (documento de Home, secciones 1 a 4) cuando no hay ningún medicamento registrado.

### 2.1 Zona fija
- El saludo personalizado se mantiene ("Hola, María"), ya que sigue orientando al usuario en su espacio.
- Debajo del saludo, una línea de contexto distinta a la del Home con datos (ej. "Empecemos a cuidar tu salud").
- El indicador de progreso general del día **no se muestra** (no hay nada que contar todavía), ni siquiera como "0 de 0". En su lugar, un mensaje breve de bienvenida (ej. "Aún no tienes medicamentos registrados"), en una tarjeta del mismo tamaño que la del progreso, con un ícono de reloj.
- La tarjeta de "Próxima toma" se reemplaza por una **tarjeta de invitación a registrar el primer medicamento**, con el mismo tamaño y jerarquía visual que ocuparía normalmente esa tarjeta.

### 2.2 Contenido de la tarjeta de invitación
- Ícono o ilustración simple relacionada con medicamentos (no una foto genérica de medicamento, para no confundir con un registro real). La ilustración no lleva un "+" propio ni ningún otro elemento que parezca tocable: la única acción es el botón.
- Título "Registra tu primer medicamento" y un texto breve explicando el valor de la app (ej. "Agrega tu primer medicamento para empezar a recibir recordatorios a tiempo").
- Botón de acción principal: **"Agregar medicamento"**, que lleva directo al primer paso del flujo de Registro (documento de Registro, sección 3).

**Por qué reemplazar la tarjeta y no solo ocultarla:** dejar un espacio vacío donde normalmente va la acción más importante de la pantalla (documento de Home, sección 3) comunicaría que algo falta o está roto, en vez de comunicar que es simplemente el punto de partida. Convertir ese mismo espacio en la invitación a registrar mantiene la misma jerarquía visual — "aquí va lo más importante" — solo que la acción más importante en este momento es registrar, no confirmar una toma.

### 2.3 Zona scrolleable
- El indicador de adherencia (documento de Home, sección 4.1) no se muestra — no hay datos de adherencia que resumir todavía.
- La lista de medicamentos tomados se reemplaza por un mensaje simple y corto (ej. "Aquí verás tu historial una vez que registres tu primer medicamento"), en una tarjeta sin ilustración, sin ícono y sin chips de estado de ejemplo, para no duplicar la atención que ya está puesta en la tarjeta de invitación de la zona fija.

Referencia visual: `referencias/home-estado-inicial.png`.

**Por qué no repetir la ilustración abajo:** la tarjeta de invitación en la zona fija ya es la acción principal de la pantalla; agregar una segunda ilustración similar en la zona scrolleable competiría por atención sin aportar una acción adicional, y el usuario ya tiene claro qué hacer desde la parte fija.

---

## 3. Estado vacío en el Historial de adherencia

Si un usuario nuevo llega al Historial (documento de Historial) antes de registrar cualquier medicamento:

- El calendario se muestra igual, pero sin ningún día marcado con estado (todos aparecen como "sin datos").
- Mensaje breve sobre el calendario (ej. "Tu historial aparecerá aquí una vez que empieces a registrar tomas").
- Botón secundario que lleva al Registro, por si el usuario llegó a esta pantalla antes que al Home.

**Por qué mostrar el calendario vacío en vez de ocultar la pantalla completa:** mantener la estructura visual normal, solo sin datos, ayuda al usuario a entender qué tipo de información encontrará ahí en el futuro, en vez de encontrarse con una pantalla completamente distinta que tendría que volver a interpretar más adelante.

---

## 4. Transición al primer registro

- Al completar el primer registro desde el estado vacío (documento de Registro, paso 4 de confirmación), el usuario regresa al Home, que ahora debe mostrar su contenido normal: tarjeta de "Próxima toma" con el medicamento recién creado, e indicador de progreso del día.
- No se requiere ningún mensaje de éxito adicional más allá de ver el Home ya con su información real — el cambio de la tarjeta de invitación a la tarjeta de próxima toma es en sí mismo la confirmación de que el registro funcionó.

**Por qué no agregar una pantalla de éxito intermedia:** el propio cambio visual del Home (de estado vacío a estado con datos) ya comunica que la acción se completó correctamente; una pantalla adicional de confirmación sería un paso extra sin necesidad, sobre todo para un usuario que ya pasó por 4 pasos de registro y solo quiere ver el resultado.

---

## 5. Consideraciones de diseño

- Texto grande y alto contraste, consistente con el resto de la app (documento de especificaciones, sección 3.3).
- El botón "Agregar medicamento" en la tarjeta de invitación debe tener la misma área táctil amplia (mínimo ~48dp) que los botones de acción de la tarjeta de próxima toma en el estado normal.
- Ningún estado vacío debe presentar más de una acción principal — siempre "Agregar medicamento" como única llamada a la acción, para no generar indecisión.

---

## 6. Fuera de alcance para este documento

- Onboarding introductorio previo al Home (ej. pantallas de bienvenida tipo carrusel explicando la app antes del primer registro) — no está definido si el MVP incluye este tipo de introducción o si el usuario llega directo al Home vacío tras crear su cuenta.
- Estado vacío específico del modo cuidador con perfiles múltiples (ej. un cuidador que aún no vinculó a ningún paciente) — se trata como un caso relacionado pero distinto, ya que ahí lo que falta no es un medicamento sino un perfil vinculado.

---

## 7. Pendiente de definir

- Si existe una secuencia de bienvenida/onboarding antes de llegar al Home vacío, o si el registro del primer medicamento es la única guía inicial.
- Si el estado vacío del modo cuidador (perfil sin pacientes vinculados) sigue el mismo patrón de tarjeta de invitación, y qué acción reemplazaría a "Agregar medicamento" en ese caso (ej. "Vincular paciente").
- ~~Si se debe distinguir "nunca ha registrado nada" de "registró y luego eliminó todo"~~ — **Resuelto (2026-11-28):** no se distingue. Ambos casos muestran el mismo estado vacío de este documento, y no se agrega ningún campo al esquema. Eliminar es una acción total e irreversible pensada para altas hechas por error (`004-database-design.md`, sección 3.5), así que volver al punto de partida es el resultado esperado, y la invitación a "Agregar medicamento" es igual de válida en los dos casos.
