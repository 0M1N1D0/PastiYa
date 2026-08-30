# PastiYa — UI de Navegación

Guía de referencia para la estructura de navegación general de la app, en base a las cinco pantallas ya documentadas (Home, Registro, Historial, Detalle/Edición, Estado vacío) y la pantalla de Ajustes.

---

## 1. Objetivo de este documento

Definir cómo se conectan entre sí las pantallas ya especificadas, y qué patrón de navegación las organiza. Los documentos 001 a 006 ya mencionan puntos de entrada y salida entre pantallas (ej. 006 hace referencia a un "documento 001-navigation-mvp" que hasta ahora no existía formalmente), así que este documento formaliza esa capa que hasta ahora estaba implícita.

**Por qué era necesario resolver esto ahora y no antes:** cada pantalla se documentó de forma individual, resolviendo su propio contenido, pero ninguna definía el "cómo llego aquí" y "a dónde voy después" de forma centralizada. Sin este documento, el riesgo es que cada pantalla termine con su propio criterio de navegación (una con menú lateral, otra con pestañas, otra con botón flotante), generando una experiencia inconsistente.

---

## 2. Principio rector: la navegación se decide por el usuario más exigente, no por el más frecuente

El público objetivo de PastiYa incluye adultos mayores y personas con tratamientos múltiples — usuarios para quienes una navegación ambigua no es una molestia menor, sino una barrera real para usar la app. Por eso, ante cualquier decisión de este documento donde exista una opción "más simple pero más limitada" y otra "más flexible pero más compleja", se prioriza la primera.

**Por qué este criterio y no el de cubrir todos los casos posibles:** un patrón de navegación que intenta anticipar cada necesidad (menús anidados, accesos múltiples a lo mismo, iconografía sin texto) termina siendo más difícil de aprender que uno reducido y predecible. Para este público, es mejor una navegación con menos opciones pero memorizable de inmediato, que una completa pero que exige interpretación.

---

## 3. Estructura general: barra de navegación inferior fija (bottom tab bar)

Se define una **barra de navegación inferior, fija y siempre visible**, con un número reducido de accesos directos a las pantallas de uso frecuente.

| Pestaña | Pantalla destino | Documento |
|---|---|---|
| **Inicio** | Home | 001-home-page-ui |
| **Historial** | Historial de Adherencia (Calendario) | 003-adherence-history-ui |
| **Más** | Ajustes | 006-settings-ui |

**Por qué solo tres pestañas:** son las únicas pantallas que el usuario necesita **consultar de forma recurrente**, no solo de paso. Home responde "qué me toca ahora", Historial responde "cómo he estado", y Ajustes agrupa todo lo demás que no es parte del flujo diario (documento 006, sección 1). Tres accesos es un número que se memoriza sin esfuerzo, y dentro de los límites recomendados de accesibilidad para no saturar la barra con íconos pequeños y poco diferenciados.

**Por qué no incluir Registro ni Detalle/Edición como pestañas propias:** ambas son pantallas de **acción puntual**, no de consulta recurrente. El usuario no entra a "ver" el Registro como entra a ver su Historial; entra a completar una tarea específica y sale. Convertirlas en pestañas fijas ocuparía espacio permanente en la barra por una acción ocasional, y competiría visualmente con las tres pantallas que sí se usan todos los días.

### Consideraciones de diseño de la barra
- Cada pestaña combina **ícono + texto** (nunca solo ícono), consistente con el criterio de accesibilidad ya usado en el resto de la app para no depender de una sola señal visual (documento 001, sección 4.2; documento 003, sección 4.2).
- Área táctil amplia por pestaña (mínimo ~48dp de alto), igual que el resto de los controles principales de la app.
- La pestaña activa se distingue con color e ícono relleno (o equivalente), no solo con un cambio sutil de tono, para que quede claro en qué pantalla está el usuario en todo momento.
- La barra permanece visible en Inicio, Historial y Ajustes. Se oculta únicamente en el flujo de Registro (ver sección 5), donde el foco debe estar en completar los pasos sin distracciones.

---

## 4. Botón de acción para agregar medicamento

Registrar un medicamento nuevo es una acción frecuente en las primeras semanas de uso, pero no diaria una vez que el usuario ya tiene sus tratamientos configurados. Por eso no es una pestaña, pero tampoco debe quedar escondida dentro de Ajustes.

### Puntos de entrada al Registro
- **Tarjeta de invitación en el Home vacío**, botón "Agregar medicamento" (documento 005, sección 2.2) — punto de entrada principal para un usuario nuevo.
- **Botón flotante extendido (FAB) con ícono "+" y el texto "Agregar"**, visible en la esquina inferior de las pantallas **Inicio** e **Historial** una vez que el usuario ya tiene medicamentos registrados, sin cubrir la barra de navegación ni la tarjeta de próxima toma.

**Por qué el FAB debe llevar texto y no solo el símbolo "+":** el "+" como sinónimo de "agregar algo nuevo" es una convención aprendida de apps modernas, y no todo el público objetivo tiene esa referencia previa. Un botón flotante, por diseño, es pequeño y no tiene contexto alrededor que ayude a interpretarlo — si el usuario no reconoce el símbolo, no hay ninguna otra pista en pantalla que le diga qué hace. Esto es el mismo criterio ya aplicado a la barra de navegación (sección 3): ícono + texto siempre, nunca solo ícono. El costo de un FAB extendido es que ocupa algo más de espacio horizontal que uno circular; para este público, esa claridad vale más que el espacio ahorrado.

**Por qué un botón flotante y no solo el botón del estado vacío:** una vez que el usuario ya tiene medicamentos registrados, la tarjeta de invitación desaparece (documento 005, sección 4), pero la necesidad de agregar un medicamento nuevo no desaparece con ella — un tratamiento nuevo puede empezar en cualquier momento. El FAB da una salida directa a esa acción sin necesidad de rodear por Ajustes, que sería un lugar poco intuitivo para "agregar algo" (Ajustes se asocia a configurar, no a crear contenido nuevo, documento 006, sección 1).

**Por qué en Inicio e Historial y no en las tres pestañas:** Ajustes es una pantalla de configuración, no de gestión de medicamentos; agregar el FAB ahí generaría una expectativa fuera de lugar. Limitarlo a las dos pantallas donde el usuario realmente piensa en sus medicamentos (verlos hoy, o revisar su historial) mantiene el botón relevante en su contexto.

---

## 5. Pantallas de acceso contextual (fuera de la barra de navegación)

Estas pantallas no tienen acceso directo desde la barra; se llega a ellas siempre desde una acción específica en otra pantalla, y se regresa al mismo punto del que se partió.

### 5.1 Registro de medicamento (documento 002)
- **Entrada:** tarjeta de invitación del Home vacío (005) o botón flotante "+" (sección 4 de este documento).
- **Salida:** al guardar (paso 4, confirmación) o al cancelar el registro, el usuario regresa a la pantalla desde la que entró (Home o Historial).
- **Comportamiento de la barra de navegación:** se oculta durante todo el flujo de pasos, para que el usuario no abandone el registro a medio camino por error al tocar otra pestaña. El botón "Atrás" del wizard (documento 002, sección 2) es la única forma de retroceder dentro del flujo; salir del todo requiere el mecanismo de confirmación de descarte ya definido (documento 002, sección 7).

**Por qué ocultar la barra aquí y no en otras pantallas:** el Registro es un flujo de varios pasos donde interrumpirlo a medio llenar (ej. tocando "Historial" sin querer) puede hacer perder información ya capturada. Ocultar la barra durante este flujo específico reduce ese riesgo, sin afectar la navegación normal del resto de la app.

### 5.2 Detalle y Edición de medicamento (documento 004)
- **Entrada:** desde la tarjeta de próxima toma en Home, la lista de tomas del Home, o el detalle de un día en Historial (documento 004, sección 2).
- **Salida:** botón "Atrás" o ícono de cierre en la parte superior, que regresa siempre a la pantalla de origen (no a un destino fijo), para no romper el contexto en el que el usuario estaba (ej. si venía de un día específico del Historial, debe volver a ese mismo día, no al Home).
- **Comportamiento de la barra de navegación:** permanece visible, ya que esta pantalla no es un flujo de varios pasos como el Registro — es una consulta puntual de la que se puede salir en cualquier momento sin riesgo de perder información a medio capturar (los cambios solo se guardan al confirmar, documento 004, sección 5).

### 5.3 Estado vacío / Onboarding (documento 005)
- No es una pantalla independiente, sino una variante de Home e Historial (documento 005, sección 1). No requiere reglas de navegación propias más allá de las ya definidas para esas dos pantallas.

---

## 6. Selector de perfil en modo cuidador

El documento 006 (sección 5) y el documento 003 (sección 6) ya asumen la existencia de un selector de perfil para cuidadores con múltiples pacientes vinculados, pero ninguno definía formalmente dónde vive ni cómo se comporta al navegar. Se resuelve aquí, por ser una decisión de navegación.

- El selector de perfil activo se ubica **en la parte superior de Inicio e Historial**, por encima incluso del saludo/encabezado, visible de inmediato al entrar a cualquiera de las dos pantallas.
- Al cambiar de perfil, ambas pantallas (Inicio e Historial) se actualizan para reflejar los datos del paciente seleccionado; el perfil elegido se mantiene al moverse entre pestañas, hasta que el usuario lo cambie explícitamente.
- Ajustes **no** muestra este selector en su encabezado — administrar perfiles vinculados (vincular, desvincular) es una acción de configuración de la cuenta completa, no de un paciente en particular (documento 006, sección 5), y por eso vive dentro de la sección "Modo cuidador" de Ajustes en lugar de un selector superior.

**Por qué el mismo perfil seleccionado persiste entre Inicio e Historial:** obligar al cuidador a volver a elegir el paciente cada vez que cambia de pestaña sería repetir una misma decisión varias veces en una sola sesión. Mantener el perfil activo mientras el cuidador navega entre las dos pantallas de consulta reduce esa fricción, y es consistente con el criterio ya usado en el documento de Historial (sección 6): "no se mezclan datos de distintos pacientes en una misma vista".

---

## 7. Mapa de navegación completo

```
Barra de navegación inferior (siempre visible salvo en Registro)
│
├── Inicio ──────────────┐
│   (selector de perfil)  │
│                         ├── FAB "+ Agregar" ──→ Registro de medicamento (wizard, 4 pasos)
│                         │                     │
│                         │                     └── al guardar/cancelar → regresa a Inicio o Historial (según origen)
│                         │
│                         └── toca un medicamento ──→ Detalle y Edición
│                                                            │
│                                                            └── Atrás/cerrar → regresa a la pantalla de origen
│
├── Historial ───────────┐
│   (selector de perfil)  │
│                         ├── FAB "+ Agregar" ──→ Registro de medicamento
│                         │
│                         └── toca un día del calendario ──→ detalle del día (dentro de la misma pantalla)
│                                    │
│                                    └── toca un medicamento del detalle ──→ Detalle y Edición
│
└── Más (Ajustes)
        ├── Accesibilidad
        ├── Cuenta y perfil
        ├── Modo cuidador (vincular/desvincular pacientes)
        ├── Notificaciones y recordatorios
        ├── Suscripción (Premium)
        └── Legal y soporte
```

---

## 8. Consideraciones de accesibilidad transversales a la navegación

- **Consistencia de posición:** la barra inferior ocupa siempre el mismo lugar y orden de pestañas; no se reordena ni se oculta salvo en el caso ya justificado del Registro (sección 5.1). Un usuario mayor que memoriza "Historial está en el segundo botón" debe poder confiar en que eso no cambia.
- **Ícono + texto siempre visibles**, nunca solo íconos, tanto en la barra inferior como en el FAB de agregar medicamento (documento 001, sección 4.2; documento 003, sección 4.2; sección 4 de este documento).
- **Nada de gestos como único mecanismo de navegación** (ej. deslizar para volver): todo cambio de pantalla debe tener también un botón visible, ya que los gestos son menos descubribles y más difíciles de ejecutar con precisión para parte de este público.
- **Retorno predecible:** salir de una pantalla contextual (Detalle/Edición, Registro) siempre regresa al punto exacto de origen, nunca a un destino genérico como "Inicio", para no desorientar al usuario sobre "dónde estaba".

---

## 9. Fuera de alcance para este documento

- Navegación específica de las funciones Premium (documento 006, sección 7) — se resolverá cuando cada función tenga su propio documento; este documento solo confirma que todas entran por Ajustes.
- Diseño visual de los íconos de la barra de navegación (forma, color exacto) — corresponde a la etapa de diseño visual.
- Comportamiento de navegación ante notificaciones push (ej. a qué pantalla lleva tocar un recordatorio) — no está definido en ninguno de los documentos existentes.

---

## 10. Pendiente de definir

- Si el estado vacío del modo cuidador (perfil sin pacientes vinculados, documento 005, sección 7) afecta la visibilidad del selector de perfil en Inicio e Historial, o si el selector simplemente no aparece hasta que exista al menos un paciente vinculado.
- Comportamiento exacto del FAB cuando la pantalla está en scroll (¿permanece fijo, se oculta al bajar y reaparece al subir, o se mantiene siempre visible?).
- Si se requiere algún tipo de onboarding/tutorial inicial que explique la barra de navegación la primera vez que el usuario la ve (relacionado con el pendiente ya abierto en el documento 005, sección 7, sobre una posible secuencia de bienvenida).
- A qué pantalla debe llevar una notificación push al tocarla: directo a confirmar la toma desde la propia notificación, o a Inicio con la tarjeta de próxima toma ya visible.
