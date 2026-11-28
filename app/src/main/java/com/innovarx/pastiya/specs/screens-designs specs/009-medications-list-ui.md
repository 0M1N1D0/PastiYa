# PastiYa — UI de Mis Medicamentos (pestaña "Medicamentos")

Guía de referencia para la pestaña **Medicamentos** de la barra de navegación (`007-navigation-ui.md`, sección 3). En ella el usuario **da de alta** medicamentos nuevos y **abre los existentes para modificarlos**. Cubre la "futura lista general de Mis medicamentos" que `004-medication-detail-edit-ui.md` (sección 2) dejaba fuera de alcance.

---

## 1. Objetivo de la pantalla

Ser el lugar fijo donde el usuario gestiona *qué* medicamentos tiene registrados, sin depender de *cuándo* le toca tomarlos.

**Por qué hace falta una pantalla propia:** Inicio y Calendario muestran **tomas** (eventos con hora y estado), no **medicamentos**. Un medicamento solo aparece en Inicio si tiene una toma reciente o próxima. Un medicamento PRN, uno con días alternos o uno archivado puede no aparecer en ninguna de las dos durante días. Sin esta pantalla, el usuario no tendría un camino confiable para encontrar un medicamento y modificarlo, archivarlo o eliminarlo.

---

## 2. Estructura general

De arriba hacia abajo:

1. Encabezado con el título de la pantalla ("Mis medicamentos") y, debajo, el conteo (ej. "6 activos · 2 archivados"; se omite la parte de archivados si no hay ninguno).
2. Botón **"Agregar medicamento"** (sección 3).
3. Lista de medicamentos **activos** (sección 4).
4. Sección **"Archivados"**, plegada por defecto (sección 5).

---

## 3. Botón "Agregar medicamento"

- Botón principal de la pantalla, con ícono "+" **y** el texto "Agregar medicamento", nunca solo el símbolo (`007-navigation-ui.md`, sección 4).
- Ubicado arriba de la lista, siempre visible sin hacer scroll. Usa la forma de cápsula y el color de botón primario del sistema de diseño (`003-design.md`).
- Abre el flujo de Registro (`002-medication-registration-ui.md`). Al guardar o cancelar, el usuario regresa a esta pantalla, y el medicamento nuevo aparece en la lista de activos.
- Área táctil mínima de ~48dp, como el resto de los controles principales.

**Por qué arriba y no flotante:** esta es la pantalla de gestión de medicamentos, así que agregar es su acción principal y no tiene que competir con ninguna otra. Fijarlo arriba lo deja en un lugar predecible. Un botón flotante podría tapar la última fila de la lista.

---

## 4. Lista de medicamentos activos

Una fila por medicamento con `status = ACTIVE`, ordenada alfabéticamente por nombre.

**Cada fila muestra:**
- Foto del medicamento (o ícono genérico según la forma, igual que en el Home, `001-home-page-ui.md`, sección 3).
- Nombre.
- Dosis con su unidad (ej. "1 cápsula", "10 ml").
- Resumen del horario en lenguaje simple (ej. "Cada 8 horas · desde 7:00 am", "Lun, mié y vie · 6:00 am", "Según sea necesario"), con el mismo formato que `004-medication-detail-edit-ui.md` (sección 4). Va en un chip con ícono según el tipo:
  - Reloj, en `primario-50`/`primario-700`, para horario fijo (todos los días).
  - Calendario, en los mismos colores, para patrones con días concretos.
  - "+", en gris (`neutro-100`/`neutro-700`), para "Según sea necesario", porque es el único caso sin recordatorios y conviene distinguirlo a simple vista. Va en gris y no en ámbar porque el ámbar se reserva para el estado "Pospuesto" de una toma (`003-design.md`, sección 3).
- Chevron ">" que indica que la fila se puede abrir.

Las filas van dentro de una tarjeta con el encabezado "ACTIVOS" y una etiqueta "A–Z" que recuerda el orden.

Referencia visual: `referencias/referencia-medicamentos.png`.

**Al tocar una fila** se abre Detalle/Edición (`004-medication-detail-edit-ui.md`). Desde ahí el usuario modifica, archiva o elimina el medicamento. Al salir, regresa a esta lista (`007-navigation-ui.md`, sección 5.2).

**Por qué orden alfabético y no por próxima toma:** el usuario llega aquí buscando un medicamento por su nombre, no por su hora; el orden por hora ya lo resuelve Inicio. El orden alfabético también es estable: la posición de cada medicamento no cambia a lo largo del día.

**Por qué esta lista no tiene botones Tomado/Omitido/Pospuesto:** confirmar tomas es responsabilidad de Inicio (`001-home-page-ui.md`, sección 3). Repetir esos botones aquí daría dos lugares para la misma acción, y una pantalla de gestión no debe mezclarse con la acción diaria.

---

## 5. Sección "Archivados"

- Debajo de los activos, un encabezado plegable "Archivados (N)", cerrado por defecto. No se muestra si no hay medicamentos archivados.
- Al desplegarlo, las filas usan el mismo formato que los activos, atenuadas visualmente y con la etiqueta "Archivado".
- Al tocar una fila se abre Detalle/Edición, igual que con un activo. Desde ahí se consulta su historial o se elimina definitivamente (`004-medication-detail-edit-ui.md`, sección 7). La reactivación sigue pendiente de definir en ese mismo documento (sección 9).

**Por qué mostrar los archivados aquí:** archivar existe precisamente para conservar el historial de un tratamiento terminado (`004-database-design.md`, sección 3.2). Un medicamento archivado no genera tomas, así que no aparecería en Inicio ni en la lista del día. Sin esta sección, nunca se podría volver a abrir. Va plegada para que no compita con los medicamentos que el usuario está tomando hoy.

---

## 6. Estado vacío

Si el perfil no tiene ningún medicamento (ni activo ni archivado):

- La lista se reemplaza por un mensaje breve (ej. "Aún no tienes medicamentos registrados"), con el mismo tono que el estado vacío del Home (`005-empty-state-onboarding-ui.md`, sección 2).
- El botón "Agregar medicamento" de la sección 3 sigue en su lugar y es la única acción de la pantalla (`005-empty-state-onboarding-ui.md`, sección 5: una sola acción principal en todo estado vacío).

Si solo hay archivados y ningún activo, el mensaje dice que no hay medicamentos activos y la sección "Archivados" se muestra igual.

---

## 7. Consideraciones de diseño

- Texto grande y alto contraste, consistente con el resto de la app y con el modo adulto mayor (`003-design.md`, secciones 5.1 y 5.2).
- Ningún texto fijo en el código: todo en `strings.xml` (regla del proyecto, necesaria para TalkBack).
- Selector de perfil en la parte superior cuando el modo cuidador esté activo — `[Fase 2 · Premium]` (`007-navigation-ui.md`, sección 6).

---

## 8. Fuera de alcance para este documento

- Inventario, cantidad restante y alertas de recompra — Premium (`001-PastiYa_Especificaciones.md`, sección 3).
- Búsqueda o filtros dentro de la lista. Con la cantidad de medicamentos típica de un usuario, una lista alfabética basta en el MVP.

---

## 9. Pendiente de definir

- Si la lista necesita búsqueda cuando el usuario (o un cuidador con varios pacientes) supera cierta cantidad de medicamentos.
- Reactivar un medicamento archivado: hereda el pendiente de `004-medication-detail-edit-ui.md` (sección 9) y de `004-database-design.md` (sección 11).
