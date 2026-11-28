# PastiYa — Sistema de Diseño (design.md)

Guía de referencia visual para la app. Todos los colores fueron **extraídos y medidos directamente del logotipo** (muestreo de píxeles + conversión HSL), y luego extendidos con criterios de colorimetría para formar una paleta completa y funcional. No son colores "a ojo": cada tono está documentado con su origen y su razón de ser.

---

## 1. Colorimetría del logotipo — de dónde parte todo

Al analizar el logotipo en el modelo HSL (matiz/saturación/luminosidad) se identificaron dos matices (hues) predominantes:

| Elemento del logo | Hex medido | Matiz (H) | Saturación | Luminosidad |
|---|---|---|---|---|
| Contorno navy | `#2E4E82` | 217° | 48% | 35% |
| Manecilla del reloj | `#6292E3` | 218° | 70% | 64% |
| Verde menta (medio) | `#9BE4C7` | 156° | 57% | 75% |
| Verde sombra | `#7ED3BB` | 163° | 49% | 66% |
| Fondo (arriba) | `#D7EFFE` | 203° | 95% | 92% |
| Fondo (abajo) | `#B3D5FC` | 212° | 92% | 85% |

**Hallazgo clave:** el azul (≈217°) y el verde menta (≈156-163°) están separados por **~55-60° en el círculo cromático**. Esto los convierte en una **combinación análoga** (colores vecinos, dentro de un rango de 60°), lo cual explica por qué el logo ya se siente armonioso y calmado — es una relación de bajo contraste de matiz, típica de marcas de salud/bienestar, y confirma que **azul + verde menta es una base sólida** para extender el resto de la paleta sin necesidad de "corregirla".

**Oportunidad para un acento cálido:** el azul base (217°) tiene su color **complementario exacto en ≈37°**, es decir, un **ámbar/naranja suave**. Añadir este tono da contraste real para botones, alertas y estados sin romper la armonía general — es matemáticamente la elección que más "salta" frente al azul-verde, por lo que se reserva para elementos que necesitan llamar la atención (ver sección 3).

Para el estado de "omitido" (información crítica: una dosis no tomada) se añadió un **rojo** (≈358°), fuera de la familia armónica del logo a propósito: en apps de salud, el rojo es el código universalmente reconocido para "atención/alerta", y mezclarlo con la paleta fría del logo lo haría menos reconocible como advertencia.

---

## 2. Paleta de color — tokens completos

### 2.1 Primario · Azul (identidad de marca)

| Token | Hex | Uso |
|---|---|---|
| `primario-50` | `#ECF3FE` | Fondo general de pantallas |
| `primario-100` | `#D3E3FD` | Fondos de tarjetas suaves, chips, fondo tipo el del logo |
| `primario-300` | `#A3C2F5` | Bordes suaves, estados deshabilitados |
| `primario-500` | `#6394E3` | Iconografía, manecillas, acentos decorativos — **tono exacto del logo** |
| `primario-600` | `#266BD9` | Botones primarios (fondo) con texto blanco encima |
| `primario-700` | `#2E4F84` | Texto sobre fondo claro, encabezados, contorno de ilustraciones — **tono exacto del logo** |
| `primario-900` | `#172C4F` | Texto de máximo énfasis / modo alto contraste |

### 2.2 Secundario · Menta (estado "Tomado" / positivo)

| Token | Hex | Uso |
|---|---|---|
| `menta-50` | `#EBFAF5` | Fondo de estados de éxito muy sutiles |
| `menta-100` | `#D7F4EA` | Fondo del chip "Tomado" |
| `menta-300` | `#A0DECA` | Tono medio — **prácticamente idéntico al verde del logo** |
| `menta-500` | `#4DCBA1` | Ícono de check, indicador de progreso |
| `menta-700-texto` | `#197657` | Texto sobre fondos menta claros |
| `menta-900` | `#1C5441` | Texto de máximo énfasis sobre fondo menta |

### 2.3 Acento cálido · Ámbar (estado "Pospuesto" / atención)

| Token | Hex | Uso |
|---|---|---|
| `ambar-50` | `#FEF5E7` | Fondo de avisos suaves |
| `ambar-100` | `#FBE7C5` | Fondo del chip "Pospuesto" |
| `ambar-300` | `#F5CA84` | Bordes / decorativo |
| `ambar-500` | `#EFA939` | Iconografía de aviso |
| `ambar-700-texto` | `#915D08` | Texto sobre fondos ámbar claros |

### 2.4 Danger · Rojo (estado "Omitido" / crítico)

| Token | Hex | Uso |
|---|---|---|
| `rojo-50` | `#FDECED` | Fondo de alertas suaves |
| `rojo-100` | `#FBD0D1` | Fondo del chip "Omitido" |
| `rojo-300` | `#EF8F93` | Bordes / decorativo |
| `rojo-500` | `#DF494E` | Iconografía de alerta |
| `rojo-700-texto` | `#A51D22` | Texto sobre fondos rojos claros, o texto de alerta sobre blanco |

### 2.5 Neutros (grises con tinte azulado, coherentes con el matiz 217° del logo)

| Token | Hex | Uso |
|---|---|---|
| `neutro-0` | `#FFFFFF` | Blanco puro — tarjetas, superficies |
| `neutro-50` | `#F4F6FA` | Fondo alterno |
| `neutro-100` | `#E8EBF3` | Separadores, líneas divisorias |
| `neutro-300` | `#C3C8D5` | Bordes, íconos inactivos |
| `neutro-500` | `#858EA3` | Texto terciario, placeholders |
| `neutro-700` | `#4E5974` | Texto secundario |
| `neutro-900` | `#1D2434` | Texto principal |

**Por qué grises con tinte azul y no grises neutros puros:** un gris 100% neutro (sin matiz) se sentiría "frío" e inconsistente al lado de una paleta tan claramente azul. Usar el mismo matiz (217-222°) a baja saturación mantiene coherencia visual en toda la app, incluso en los elementos más discretos como líneas divisorias.

---

## 3. Colores de estado (mapeo funcional)

Directamente ligados a las acciones del MVP (Tomado / Omitido / Pospuesto):

| Estado | Color principal | Fondo de chip | Texto de chip |
|---|---|---|---|
| **Tomado** | `menta-500` | `menta-100` | `menta-700-texto` |
| **Omitido** | `rojo-500` | `rojo-100` | `rojo-700-texto` |
| **Omitida (vencida)** | `rojo-500` | `rojo-100` | `rojo-700-texto` |
| **Pospuesto** | `ambar-500` | `ambar-100` | `ambar-700-texto` |
| **Pendiente** (aún no llega la hora) | `primario-500` | `primario-100` | `primario-700` |

**Por qué no usar solo color:** cada estado debe llevar también un ícono distinto, no solo el color de fondo — esto es obligatorio para usuarios con daltonismo, y ya quedó establecido como requisito en `home-page-ui.md`: ✓ para tomado, ⏱ para pospuesto, ✕ para omitido (el usuario lo marcó así explícitamente), ⊘ para omitida-vencida (nadie respondió dentro del minuto de gracia, `004-database-design.md` sección 3.6) — mismo color que "Omitido" porque para el usuario el resultado es el mismo (no se tomó), pero con ícono propio para que quede claro que fue el sistema, no él, quien cerró esa toma.

### 3.1 Estados por día del calendario

El calendario de adherencia (`003-adherence-history-ui.md`, sección 4.2) necesita, además, un estado **por día** que resuma varias tomas — distinto de los estados por toma de la tabla anterior:

| Estado del día | Color principal | Fondo | Ícono |
|---|---|---|---|
| **Completo** | `menta-500` | `menta-100` | ✓ |
| **Parcial** | `ambar-500` | `ambar-100` | ◐ |
| **En curso** | `primario-500` | `primario-100` | ⏳ |
| **Omitido** | `rojo-500` | `rojo-100` | ✕ |
| **Sin datos / futuro** | `neutro-300` | sin relleno | — |

**Por qué reutilizar los mismos tokens que los estados por toma:** el usuario ya aprendió la asociación color→significado en la tarjeta de próxima toma y la lista del Home; usar `menta` para "todo bien" y `rojo` para "no se cumplió" también a nivel de día evita introducir un segundo lenguaje de color. "En curso" reutiliza el mismo `primario-500`/`primario-100` que "Pendiente" por toma, ya que ambos comunican lo mismo: "todavía no se resuelve, no es un juicio final". "Parcial" y "Sin datos" no tenían token asignado hasta ahora — ícono ◐ (medio lleno) para Parcial refuerza visualmente "ni todo ni nada" sin depender solo del ámbar, que ya se usa para "Pospuesto" por toma.

---

## 4. Validación de contraste (WCAG 2.1)

Se calculó el ratio de contraste real (luminancia relativa) para las combinaciones de texto más usadas. Mínimo aceptable: **4.5:1 (AA)** para texto normal, idealmente **7:1 (AAA)** dado el público objetivo (adultos mayores).

| Combinación | Ratio | Nivel |
|---|---|---|
| `neutro-900` sobre `neutro-0` (texto principal / blanco) | 15.51:1 | AAA |
| `neutro-900` sobre `primario-50` (texto principal / fondo app) | 13.90:1 | AAA |
| `primario-700` sobre `neutro-0` (encabezados) | 8.18:1 | AAA |
| Blanco sobre `primario-600` (texto de botón primario) | 5.01:1 | AA |
| Blanco sobre `primario-700` (texto sobre azul oscuro) | 8.18:1 | AAA |
| `neutro-900` sobre `menta-300` (texto sobre chip tomado, versión sólida) | 10.19:1 | AAA |
| `menta-700-texto` sobre `menta-50` | 5.18:1 | AA |
| `ambar-700-texto` sobre `ambar-50` | 5.15:1 | AA |
| `rojo-700-texto` sobre `rojo-50` | 6.57:1 | AA (cerca de AAA) |
| `neutro-700` sobre `neutro-50` (texto secundario) | 6.46:1 | AA |

**Nota importante:** `primario-500` (`#6394E3`, el tono exacto del logo) **no** pasa el mínimo de texto (3.05:1 con blanco encima) — por eso existe `primario-600`, un paso más oscuro, específicamente para texto/botones. `primario-500` se reserva para íconos, ilustraciones y acentos decorativos, donde el umbral de contraste requerido es menor (3:1 para elementos gráficos, no texto).

### 4.1 Modo de alto contraste

Resuelve `contradicciones.md`, B1: `006-settings-ui.md` (sección 3.2) y `app_settings.high_contrast_enabled` (`004-database-design.md`) ya daban por hecho este interruptor, pero esta sección nunca había definido qué colores aplica al activarse.

**Hallazgo al revisar los chips reales:** la tabla de arriba valida `texto-700` sobre fondo `-50` (ej. `menta-700-texto` sobre `menta-50`: 5.18:1), pero los chips de estado (sección 3) en realidad usan fondo `-100`, un poco más oscuro y con todavía menos contraste: `menta-700-texto` sobre `menta-100` da **4.78:1**, `ambar-700-texto` sobre `ambar-100` da **4.60:1** — apenas por encima del mínimo AA (4.5:1), lejos de AAA. Son justamente las combinaciones que este modo existe para corregir.

**Decisión (2026-09-03):** el modo alto contraste no introduce una paleta paralela de colores nuevos — reutiliza los mismos fondos ya definidos en la sección 2 y fuerza dos cambios:

1. **Todo texto pasa a negro puro (`#000000`)** sobre fondos claros, y a blanco puro (`#FFFFFF`) sobre fondos sólidos oscuros. Esto reemplaza tanto los tonos "-700-texto" (`menta-700-texto`, `ambar-700-texto`, `rojo-700-texto`, `primario-700`) como el escalón de texto secundario/terciario (`neutro-700`, `neutro-500`): el modo colapsa deliberadamente esa jerarquía sutil de grises a un solo negro, porque distinguir "texto secundario un poco más claro" es exactamente el tipo de matiz que este modo existe para eliminar.
2. **Los botones de fondo sólido usan `primario-900` en vez de `primario-600`** (la única combinación de botón validada arriba). `primario-900` ya estaba reservado para "modo alto contraste" desde que se definió en la sección 2.1 — esta es la primera vez que ese uso queda concretado.

| Combinación | Modo estándar | Modo alto contraste |
|---|---|---|
| Texto de chip "Tomado" sobre `menta-100` | `menta-700-texto` → 4.78:1 (AA) | negro → **18.02:1 (AAA)** |
| Texto de chip "Pospuesto" sobre `ambar-100` | `ambar-700-texto` → 4.60:1 (AA) | negro → **17.34:1 (AAA)** |
| Texto de chip "Omitido" sobre `rojo-100` | `rojo-700-texto` → 5.38:1 (AA) | negro → **15.04:1 (AAA)** |
| Texto de chip "Pendiente" sobre `primario-100` | `primario-700` → 6.30:1 (AA) | negro → **16.18:1 (AAA)** |
| Texto secundario sobre `neutro-50` | `neutro-700` → 6.46:1 (AA) | negro → **19.41:1 (AAA)** |
| Texto de botón primario sobre fondo sólido | blanco sobre `primario-600` → 5.01:1 (AA) | blanco sobre `primario-900` → **13.91:1 (AAA)** |

**Distinción entre estados sin depender del color de texto:** al pasar los cuatro chips de estado (Tomado/Pospuesto/Omitido/Pendiente) a compartir el mismo negro de texto, la diferencia entre ellos deja de notarse por el tono del texto. Se preserva con lo que ya era obligatorio por daltonismo (sección 3, nota "por qué no usar solo color"): el **ícono propio de cada estado**, reforzado con un **borde sólido de 2dp en el tono `-500` correspondiente** (`menta-500`, `ambar-500`, `rojo-500`, `primario-500`) alrededor del chip — el mismo tono ya usado en iconografía, que supera el umbral de 3:1 exigido para elementos gráficos (nota de arriba).

**Qué no cambia:** los fondos de pantalla y tarjeta (`primario-50`, `neutro-0`) ya pasaban AAA junto con `neutro-900` (13.90:1 y 15.51:1, tabla de arriba) — el modo alto contraste no toca los fondos, solo endurece el texto que va encima.

**Relación con el modo adulto mayor:** son dos interruptores independientes en Ajustes (`006-settings-ui.md`, secciones 3.1 y 3.2), activables por separado o juntos. El modo adulto mayor (sección 5.2) ya recomendaba "preferir siempre las combinaciones AAA"; el modo alto contraste es lo que convierte esa preferencia en garantía, forzándola en vez de solo sugerirla.

Queda fuera de esta decisión, y sigue pendiente en `006-settings-ui.md` (sección 11), si el interruptor es independiente del tema claro/oscuro del sistema operativo o depende de él — irrelevante mientras la app no tenga modo oscuro (sección 11 de este documento).

---

## 5. Tipografía

**Fuente recomendada: Roboto** (familia del sistema en Android, con Jetpack Compose ya optimizado para ella).

**Por qué no una fuente "de personalidad" o display:** el público objetivo incluye adultos mayores y personas que dependen de esta app para no fallar en su tratamiento — la legibilidad tiene prioridad absoluta sobre la diferenciación estética. Elegir Roboto es una decisión deliberada de restricción: es una fuente altamente probada en legibilidad para pantallas Android, con soporte nativo de variantes de peso (Regular, Medium, Bold) sin depender de fuentes externas que aumenten el tiempo de carga.

### 5.1 Escala tipográfica — Modo estándar

| Rol | Tamaño | Peso | Uso |
|---|---|---|---|
| Título grande | 28sp | Bold | Nombre de medicamento en tarjeta de próxima toma |
| Título | 22sp | SemiBold (600) | Encabezados de sección |
| Subtítulo | 18sp | Medium (500) | Nombre de medicamento en lista |
| Cuerpo | 16sp | Regular | Texto general, descripciones |
| Cuerpo pequeño | 14sp | Regular | Metadatos (hora, dosis) |
| Etiqueta | 12sp | Medium (500) | Chips de estado, timestamps |

### 5.2 Escala tipográfica — Modo adulto mayor (accesibilidad)

Factor de escalado ≈ **1.3x** sobre la escala estándar, con ajustes adicionales (no es solo "agrandar el número"):

| Rol | Tamaño | Peso | Cambio vs. modo estándar |
|---|---|---|---|
| Título grande | 36sp | Bold | +8sp |
| Título | 28sp | SemiBold | +6sp |
| Subtítulo | 23sp | Medium | +5sp |
| Cuerpo | 20sp | **Medium** | +4sp, sube de Regular a Medium |
| Cuerpo pequeño | 18sp | Medium | +4sp, sube de Regular a Medium |
| Etiqueta | 16sp | Medium | +4sp |

**Ajustes adicionales del modo adulto mayor (no solo tipografía):**
- **Interlineado:** aumentar de 1.3x a **1.5x** el tamaño de fuente (más espacio entre líneas facilita el seguimiento visual).
- **Peso mínimo:** ningún texto de cuerpo baja de peso Medium (500) — el peso Regular a tamaños grandes tiende a verse "delgado" y reduce la legibilidad en pantallas de baja luminosidad.
- **Por qué subir el peso y no solo el tamaño:** un estudio de fuente en pantalla muestra que a igual tamaño, un peso más grueso mejora la velocidad de lectura en usuarios con baja visión — agrandar sin ajustar el peso es una solución incompleta.
- **Contraste preferente:** en este modo, usar siempre las combinaciones marcadas AAA en la tabla de la sección 4, evitando las de nivel AA cuando exista alternativa.
- **Objetivos táctiles (touch targets):** de 48dp mínimo (estándar Material) a **56-64dp** mínimo, especialmente en los botones Tomado/Omitido/Pospuesto de la tarjeta fija.
- **Iconografía:** nunca ícono solo, siempre acompañado de texto/etiqueta visible (no depender de que el usuario reconozca un ícono abstracto).

---

## 6. Forma y geometría — la cápsula como elemento de firma

El logotipo usa una silueta de **cápsula/pastilla** (rectángulo con extremos totalmente redondeados). Esta forma se adopta como el **elemento visual distintivo de toda la app**, no solo del ícono:

| Elemento | Radio de borde | Justificación |
|---|---|---|
| Botones de acción principal (Tomado/Omitido/Pospuesto) | Totalmente redondeado (forma "stadium", 999dp) | Máxima jerarquía visual — imita la cápsula del logo, refuerza que es la acción central de la app |
| Chips de estado | Totalmente redondeado (999dp) | Consistencia con los botones de acción |
| Tarjeta de "próxima toma" | 24dp | Redondeo generoso pero no total — se distingue de un botón, se lee como contenedor |
| Tarjetas de lista / secciones | 16dp | Redondeo moderado — jerarquía menor que la tarjeta principal |
| Inputs de formulario | 12dp | Redondeo sutil, funcional |

**Por qué esta jerarquía de radios:** usar la forma de cápsula (radio total) exclusivamente en elementos accionables (botones, chips) crea una asociación aprendida — "lo redondeado por completo se toca" — mientras que los contenedores de información (tarjetas) usan un radio menor para diferenciarse visualmente sin perder cohesión con el resto del sistema.

---

## 7. Iconografía e ilustración

Estilo derivado directamente del logotipo:

- **Contorno:** trazo definido en `primario-700` (`#2E4F84`), grosor visualmente prominente (no un ícono de línea fina) — prioriza reconocibilidad a distancia sobre delicadeza.
- **Relleno:** semi-plano con un leve degradado de luminosidad (más claro arriba, más saturado/oscuro abajo) para dar una sensación sutil de volumen, igual que la mitad verde del logo.
- **Brillo (highlight):** un trazo curvo blanco semitransparente en la esquina superior izquierda de las formas redondeadas, replicando el detalle del logo — usar con moderación, solo en ilustraciones principales, no en iconografía de UI pequeña (16-24dp).
- **Sombra:** sombra suave con tinte azul (no negro puro), usando `primario-900` a baja opacidad (~15-20%), consistente con la sombra del logo bajo la cápsula.

---

## 8. Elevación y sombras

| Nivel | Uso | Sombra sugerida |
|---|---|---|
| 0 | Fondo de pantalla | Sin sombra |
| 1 | Tarjetas de lista | `primario-900` @ 8% opacidad, blur 8dp, offset Y 2dp |
| 2 | Tarjeta fija de próxima toma | `primario-900` @ 15% opacidad, blur 16dp, offset Y 4dp |
| 3 | Modales / diálogos | `primario-900` @ 25% opacidad, blur 24dp, offset Y 8dp |

**Por qué sombras con tinte azul y no negras:** el logo ya establece este lenguaje (la sombra bajo la cápsula es azulada, no gris/negra); mantenerlo evita que las superficies elevadas se sientan "sucias" o desconectadas del resto de la paleta fría.

---

## 9. Espaciado

Escala base de 4dp, consistente con Jetpack Compose:

| Token | Valor | Uso típico |
|---|---|---|
| `spacing-xs` | 4dp | Separación entre ícono y texto |
| `spacing-sm` | 8dp | Padding interno de chips |
| `spacing-md` | 16dp | Padding interno de tarjetas, separación entre elementos de lista |
| `spacing-lg` | 24dp | Separación entre secciones |
| `spacing-xl` | 32dp | Márgenes de pantalla |

En modo adulto mayor, aumentar `spacing-md` y `spacing-lg` en +25% para dar más aire entre elementos táctiles y reducir errores de toque.

---

## 10. Referencia rápida para desarrollo (Kotlin / Jetpack Compose)

```kotlin
object PastiYaColors {
    // Primario
    val Primario50 = Color(0xFFECF3FE)
    val Primario100 = Color(0xFFD3E3FD)
    val Primario300 = Color(0xFFA3C2F5)
    val Primario500 = Color(0xFF6394E3) // tono exacto del logo
    val Primario600 = Color(0xFF266BD9) // uso en botones con texto blanco
    val Primario700 = Color(0xFF2E4F84) // tono exacto del logo
    val Primario900 = Color(0xFF172C4F)

    // Secundario (Menta / Tomado)
    val Menta100 = Color(0xFFD7F4EA)
    val Menta300 = Color(0xFFA0DECA)
    val Menta500 = Color(0xFF4DCBA1)
    val MentaTexto = Color(0xFF197657)

    // Acento cálido (Ámbar / Pospuesto)
    val Ambar100 = Color(0xFFFBE7C5)
    val Ambar500 = Color(0xFFEFA939)
    val AmbarTexto = Color(0xFF915D08)

    // Danger (Rojo / Omitido)
    val Rojo100 = Color(0xFFFBD0D1)
    val Rojo500 = Color(0xFFDF494E)
    val RojoTexto = Color(0xFFA51D22)

    // Neutros
    val Neutro0 = Color(0xFFFFFFFF)
    val Neutro50 = Color(0xFFF4F6FA)
    val Neutro100 = Color(0xFFE8EBF3)
    val Neutro300 = Color(0xFFC3C8D5)
    val Neutro500 = Color(0xFF858EA3)
    val Neutro700 = Color(0xFF4E5974)
    val Neutro900 = Color(0xFF1D2434)
}
```

---

## 11. Pendiente de definir

- Modo oscuro (dark mode) — no solicitado en esta fase, se recomienda evaluarlo como iteración futura una vez validado el modo claro + modo adulto mayor.
- Ilustraciones específicas por tipo de medicamento (pastilla, jarabe, inyección, gotas) siguiendo el estilo de la sección 7.
- Animaciones/microinteracciones al confirmar una toma (ej. el chip "Tomado" apareciendo) — se recomienda mantenerlas breves y discretas, evitando movimiento excesivo por el público objetivo.
