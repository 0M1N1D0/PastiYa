# PastiYa — UI de Home Page

Guía de referencia para la implementación de la pantalla principal (Home) de la app.

---

## 1. Saludo e indicador de progreso general

Elemento ubicado en la parte superior de la pantalla, antes de la tarjeta de próxima toma.

### Contenido
- **Saludo personalizado** con el nombre del usuario (ej. "Hola, María")
- **Indicador de progreso general del día**, mostrando de forma resumida cuántas tomas de todos los medicamentos ya se completaron respecto al total programado para hoy (ej. "3 de 5 medicamentos tomados hoy"). El total (5) incluye tomas que ya vencieron sin registrarse; el numerador (3) cuenta solo las confirmadas como "Tomado" (`004-database-design.md`, sección 3.6).

**Por qué:** un saludo personalizado genera cercanía y orienta al usuario de inmediato en que está en su espacio ("esto es mío"). El indicador de progreso da una vista general instantánea del día completo, complementando a la tarjeta de próxima toma, que solo muestra el siguiente medicamento pendiente — así el usuario entiende de un vistazo "cómo voy hoy" antes de bajar al detalle.

### Diseño
- Debajo del saludo, una línea de contexto (ej. "Así va tu día hoy").
- El progreso va en una tarjeta con:
  - Un anillo de progreso con "3 de 7" y el porcentaje.
  - La frase "3 de 7 medicamentos tomados hoy".
  - Una fila de puntos, uno por toma programada del día (sin PRN, `004-database-design.md` sección 3.7). Cada punto lleva el ícono y color del estado de la toma (`003-design.md`, sección 3). Las tomas aún pendientes van en `primario-100` con borde punteado `primario-500`, nunca en gris.

Referencia visual: `referencias/referencia-homepage.png`.

### Consideraciones de diseño
- Debe formar parte de la zona fija (no scrollea), junto con la tarjeta de próxima toma, ya que es información de contexto inmediato del día.
- Texto grande y alto contraste, consistente con el resto de la zona fija.

---

## 2. Estructura general de la pantalla

La Home se divide en dos zonas de comportamiento distinto:

| Zona | Comportamiento | Contenido |
|---|---|---|
| **Zona fija (header)** | No se mueve al hacer scroll | Saludo + progreso general del día, y Tarjeta de "Próxima toma" |
| **Zona scrolleable** | Se desplaza verticalmente | Indicador de adherencia + Lista de medicamentos tomados |

**Por qué esta división:** la acción más crítica (confirmar la toma actual) debe estar siempre visible y accesible sin importar cuánto contenido histórico tenga el usuario acumulado. Esto es especialmente importante para el público objetivo (adultos mayores, pacientes con tratamientos largos), donde una lista larga de historial no debe interferir con la acción principal del día.

---

## 3. Zona fija: Tarjeta de "Próxima toma"

Elemento anclado en la parte superior de la pantalla (sticky/fixed), siempre visible.

### Contenido
- **Foto del medicamento** (si el usuario la registró; si no, ícono genérico según la forma: pastilla, jarabe, inyección, gotas, etc.)
- **Nombre del medicamento**
- **Hora programada de la toma**
- **Dosis** (ej. "1 tableta", "10 ml")

**Diseño:**
- Encabezado "PRÓXIMA TOMA" con ícono de reloj, y la hora en un chip grande a la derecha.
- La dosis aparece **una sola vez**, bajo el nombre.
- Debajo de la dosis, una línea con el horario del medicamento (ej. "Todos los días").

### Botones de acción
Tres botones grandes, de fácil toque, visibles sin necesidad de interacción adicional:
- **Tomado**
- **Omitido**
- **Pospuesto**

### Consideraciones de diseño
- Botones con área táctil amplia (mínimo ~48dp de alto) por accesibilidad.
- Texto grande y alto contraste, alineado con el requerimiento de accesibilidad del documento de especificaciones (sección 3.3).
- Si no hay una próxima toma pendiente (ej. ya se tomaron todas las del día), la tarjeta debe indicarlo con un mensaje claro (ej. "No tienes tomas pendientes por ahora") en lugar de quedar vacía.
- Una toma que no se responde vence 1 minuto después de su hora y se registra automáticamente como omitida (`004-database-design.md`, sección 3.6): en ese momento la tarjeta avanza a la siguiente toma vigente. La toma vencida no desaparece — baja a la lista de la sección 4.2 con estado "omitida (vencida)" y **sigue siendo confirmable** desde ahí si el usuario la toma tarde.
- "Pospuesto" se puede usar un máximo de **3 veces** por toma (`004-database-design.md`, sección 3.6). Al llegar al tope, el botón deja de mostrarse y solo quedan "Tomado" y "Omitido"; si tampoco se responde, la toma vence igual que cualquier otra y pasa a "omitida (vencida)".

---

## 4. Zona scrolleable

Todo lo que está debajo de la tarjeta fija se desplaza junto en un solo scroll vertical.

### 4.1 Indicador de adherencia

Ubicado inmediatamente debajo de la tarjeta de próxima toma.

- Resumen simple y no invasivo (ej. porcentaje de adherencia semanal, o racha de días completos). Se calcula con la misma regla que la pestaña Avance (`010-progress-ui.md`, sección 2), para que ambos números coincidan siempre. El detalle completo vive en esa pestaña.
- **Toda la tarjeta "Mi adherencia" se puede tocar y lleva a la pestaña Avance** (`010-progress-ui.md`), con el período "Semana" seleccionado, que es el mismo que resume la tarjeta. Un chevron ">" en el encabezado de la tarjeta indica que se puede abrir.

**Por qué a Avance y no al Calendario:** la tarjeta muestra un porcentaje, y Avance es la pantalla que explica ese porcentaje (rachas, adherencia por medicamento) con la misma fórmula. El Calendario responde otra pregunta, cómo fue cada día, y ya tiene su propia pestaña.
- Diseño: un anillo con el porcentaje de los últimos 7 días, un mensaje breve de ánimo (ej. "¡Vas muy bien!") y el dato en palabras (ej. "Tomaste 45 de 48 tomas en los últimos 7 días"). Sin fila de días: eso es justo el detalle día por día que excluye este punto. El mensaje sigue las mismas reglas que en Avance: positivo o neutro, nunca una recomendación médica (`010-progress-ui.md`, sección 5).
- No debe mostrar el detalle día por día aquí — eso corresponde a la vista de calendario/historial completo, fuera del alcance de esta pantalla.

**Por qué:** funciona como refuerzo motivacional rápido, sin competir visualmente con la tarjeta de próxima toma ni con la lista de medicamentos.

### 4.2 Lista de medicamentos tomados

Debajo del indicador de adherencia, lista de tomas registradas, organizada como sigue:

**Agrupación por fecha (separadores de sección):**
- `Hoy`
- `Ayer`
- Para fechas anteriores: fecha explícita (ej. `Lunes, 15 de agosto`)

**Por cada toma dentro de un grupo de fecha, mostrar:**
- Foto o ícono del medicamento, en miniatura
- Nombre del medicamento y, debajo, la dosis
- Hora de la toma
- Estado (tomado / omitido / pospuesto / omitida-vencida), con indicador visual (ícono + color, no solo color, por accesibilidad para daltonismo), en un chip con forma de cápsula
- Chevron ">" que abre Detalle/Edición (`007-navigation-ui.md`, sección 5.2)

Los separadores de fecha ("Hoy", "Ayer", ...) van como chips `primario-100`.

**Orden:**
- Los grupos de fecha van de más reciente a más antiguo (Hoy → Ayer → fechas anteriores).
- Dentro de cada grupo, las tomas se ordenan cronológicamente.

**Por qué:** el separador por fecha permite that el usuario o cuidador ubique rápidamente el contexto temporal sin tener que interpretar fechas sueltas, y el orden descendente prioriza lo más reciente y relevante.

---

## 5. Resumen de jerarquía visual (de arriba hacia abajo)

1. **[Fijo]** Saludo personalizado + indicador de progreso general del día
2. **[Fijo]** Tarjeta de próxima toma (foto, nombre, hora, dosis, botones de acción)
3. **[Scroll]** Indicador de adherencia (resumen)
4. **[Scroll]** Lista de medicamentos tomados, agrupada por fecha (Hoy / Ayer / fecha específica)

---

## 6. Fuera de alcance para esta pantalla

Para no saturar la Home, quedan fuera de esta vista (van en pantallas dedicadas):
- Calendario de adherencia detallado (vista completa día por día)
- Gráficas de tendencias
- Reportes exportables en PDF
- Alertas de interacciones medicamentosas
- Gestión de inventario / recompra

---

## 7. Pendiente de definir

- Comportamiento exacto cuando hay múltiples medicamentos programados a la misma hora (¿la tarjeta fija rota entre ellos, se apilan, o se resuelve de otra forma?)
- Diseño de la tarjeta fija en modo "cuidador" con múltiples perfiles (si aplica en esta misma pantalla o se resuelve con un selector aparte)
- Estado vacío de la lista de medicamentos (usuario nuevo sin historial)
