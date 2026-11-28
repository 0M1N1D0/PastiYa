# PastiYa — UI de Navegación

Guía de referencia para la estructura de navegación general de la app, en base a las pantallas ya documentadas: Home, Registro, Historial/Calendario, Detalle/Edición, Estado vacío, Ajustes, Mis medicamentos (009) y Avance (010).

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

| Orden | Pestaña | Pantalla destino | Documento |
|---|---|---|---|
| 1 | **Inicio** | Home | 001-home-page-ui |
| 2 | **Medicamentos** | Mis medicamentos (alta y modificación) | 009-medications-list-ui |
| 3 | **Calendario** | Historial de Adherencia (Calendario) | 003-adherence-history-ui |
| 4 | **Avance** | Resumen de avance de adherencia | 010-progress-ui |
| 5 | **Más** | Ajustes | 006-settings-ui |

Esta barra sigue las referencias visuales de `referencias/` (`referencia-homepage.png`, `home-estado-inicial.png`, `referencia-medicamentos.png`). En la versión original de la referencia del Home, ya reemplazada, la pestaña 4 se llamaba "Reportes"; se renombró a **Avance**. "Reportes" sugería el reporte exportable en PDF, que es Premium (`001-PastiYa_Especificaciones.md`, sección 3.1), y el MVP no lo tiene. "Avance" describe lo que la pantalla sí muestra en el MVP: cómo va el usuario con su tratamiento.

La pestaña 3 se llama **Calendario** en la barra, aunque su documento (003) se titule "Historial de Adherencia". Es la misma pantalla. "Calendario" es la etiqueta que ve el usuario porque describe lo que encuentra al entrar.

**Por qué cinco pestañas:** cada una responde una pregunta distinta y recurrente del usuario:
- Inicio: "¿qué me toca ahora?"
- Medicamentos: "¿qué tomo y cómo lo cambio?"
- Calendario: "¿cómo me fue cada día?"
- Avance: "¿cómo voy en general?"
- Más: todo lo que no es parte del flujo diario (documento 006, sección 1).

Cinco es el máximo recomendado para una barra inferior: los íconos y textos siguen teniendo el ancho suficiente para leerse y tocarse sin error. Por eso **no se agrega una sexta pestaña**. Cualquier pantalla nueva entra por una de estas cinco, normalmente por "Más". El principio de la sección 2 se mantiene: cinco destinos fijos, siempre en el mismo orden, son más fáciles de memorizar que un menú anidado.

**Por qué Medicamentos es pestaña y Registro y Detalle/Edición no:** Registro y Detalle/Edición son **acciones puntuales**: el usuario entra a completar una tarea y sale. Medicamentos es el **lugar** donde viven esas acciones. Desde ahí el usuario da de alta un medicamento (Registro, documento 002) o abre uno existente para modificarlo, archivarlo o eliminarlo (Detalle/Edición, documento 004). Tener un lugar fijo para "mis medicamentos" evita que el alta y la edición dependan de encontrar el medicamento en la lista de tomas del Home o en un día del Calendario.

### Consideraciones de diseño de la barra
- Cada pestaña combina **ícono + texto** (nunca solo ícono), consistente con el criterio de accesibilidad ya usado en el resto de la app para no depender de una sola señal visual (documento 001, sección 4.2; documento 003, sección 4.2).
- Área táctil amplia por pestaña (mínimo ~48dp de alto), igual que el resto de los controles principales de la app.
- La pestaña activa se distingue con color e ícono relleno (o equivalente), no solo con un cambio sutil de tono, para que quede claro en qué pantalla está el usuario en todo momento.
- La barra permanece visible en las cinco pestañas y en Detalle/Edición. Se oculta únicamente en el flujo de Registro (ver sección 5), donde el foco debe estar en completar los pasos sin distracciones.

---

## 4. Dónde se agrega un medicamento

Registrar un medicamento nuevo se hace desde la pestaña **Medicamentos** (documento 009). No hay botón flotante (FAB) en ninguna pestaña.

### Puntos de entrada al Registro
- **Botón "Agregar medicamento" de la pestaña Medicamentos** (documento 009, sección 3). Es el punto de entrada normal, siempre disponible. Lleva ícono "+" y texto, nunca solo el símbolo.
- **Tarjeta de invitación en el Home vacío**, botón "Agregar medicamento" (documento 005, sección 2.2). Es un atajo para el usuario nuevo, que todavía no conoce la barra. Desaparece en cuanto existe el primer medicamento (documento 005, sección 4).
- **Botón secundario del Calendario vacío** (documento 005, sección 3). Es el mismo atajo, para quien llega primero al Calendario.

**Por qué ya no hay FAB en Inicio y Calendario:** una versión anterior de este documento ponía un FAB "+ Agregar" en Inicio e Historial porque no existía un lugar fijo para gestionar medicamentos. Con la pestaña Medicamentos, ese lugar existe. Un FAB en Inicio agregaría una segunda acción flotante que compite con la tarjeta de próxima toma, que es la acción más importante de la app (documento 001, sección 3). Las referencias visuales del Home (`referencias/referencia-homepage.png` y `referencias/home-estado-inicial.png`) tampoco lo incluyen.

**Por qué el botón de agregar lleva texto y no solo el símbolo "+":** el "+" como sinónimo de "agregar algo nuevo" es una convención aprendida de apps modernas, y no todo el público objetivo la conoce. Es el mismo criterio de la barra de navegación (sección 3): ícono + texto siempre, nunca solo ícono.

---

## 5. Pantallas de acceso contextual (fuera de la barra de navegación)

Estas pantallas no tienen acceso directo desde la barra; se llega a ellas siempre desde una acción específica en otra pantalla, y se regresa al mismo punto del que se partió.

### 5.1 Registro de medicamento (documento 002)
- **Entrada:** botón "Agregar medicamento" de la pestaña Medicamentos (009), o los atajos de los estados vacíos de Inicio y Calendario (005). Ver sección 4 de este documento.
- **Salida:** al guardar (paso 4, confirmación) o al cancelar el registro, el usuario regresa a la pantalla desde la que entró (Medicamentos, Inicio o Calendario).
- **Comportamiento de la barra de navegación:** se oculta durante todo el flujo de pasos, para que el usuario no abandone el registro a medio camino por error al tocar otra pestaña. El botón "Atrás" del wizard (documento 002, sección 2) es la única forma de retroceder dentro del flujo; salir del todo requiere el mecanismo de confirmación de descarte ya definido (documento 002, sección 7).

**Por qué ocultar la barra aquí y no en otras pantallas:** el Registro es un flujo de varios pasos donde interrumpirlo a medio llenar (ej. tocando "Historial" sin querer) puede hacer perder información ya capturada. Ocultar la barra durante este flujo específico reduce ese riesgo, sin afectar la navegación normal del resto de la app.

### 5.2 Detalle y Edición de medicamento (documento 004)
- **Entrada:** desde la lista de la pestaña Medicamentos (documento 009), la tarjeta de próxima toma en Home, la lista de tomas del Home, o el detalle de un día en el Calendario (documento 004, sección 2).
- **Salida:** botón "Atrás" o ícono de cierre en la parte superior, que regresa siempre a la pantalla de origen (no a un destino fijo), para no romper el contexto en el que el usuario estaba (ej. si venía de un día específico del Historial, debe volver a ese mismo día, no al Home).
- **Comportamiento de la barra de navegación:** permanece visible, ya que esta pantalla no es un flujo de varios pasos como el Registro — es una consulta puntual de la que se puede salir en cualquier momento sin riesgo de perder información a medio capturar (los cambios solo se guardan al confirmar, documento 004, sección 5).

### 5.3 Estado vacío / Onboarding (documento 005)
- No es una pantalla independiente, sino una variante de Home e Historial (documento 005, sección 1). No requiere reglas de navegación propias más allá de las ya definidas para esas dos pantallas.

---

## 6. Selector de perfil en modo cuidador — `[Fase 2 · Premium]`

`001-PastiYa_Especificaciones.md` (sección 3.2) clasifica el modo cuidador como Premium; no se construye en el MVP. Esta sección queda resuelta desde ahora, junto con el resto del mapa de navegación, para que la barra de navegación del MVP no requiera rediseño cuando el modo cuidador se active.

El documento 006 (sección 5) y el documento 003 (sección 6) ya asumen la existencia de un selector de perfil para cuidadores con múltiples pacientes vinculados, pero ninguno definía formalmente dónde vive ni cómo se comporta al navegar. Se resuelve aquí, por ser una decisión de navegación.

- El selector de perfil activo se ubica **en la parte superior de Inicio, Medicamentos, Calendario y Avance**: las cuatro pestañas que muestran datos de un paciente. Va por encima incluso del saludo/encabezado, visible de inmediato al entrar.
- Al cambiar de perfil, las cuatro pantallas se actualizan para reflejar los datos del paciente seleccionado. El perfil elegido se mantiene al moverse entre pestañas, hasta que el usuario lo cambie explícitamente.
- Ajustes **no** muestra este selector en su encabezado — administrar perfiles vinculados (vincular, desvincular) es una acción de configuración de la cuenta completa, no de un paciente en particular (documento 006, sección 5), y por eso vive dentro de la sección "Modo cuidador" de Ajustes en lugar de un selector superior.

**Por qué el mismo perfil seleccionado persiste entre pestañas:** obligar al cuidador a volver a elegir el paciente cada vez que cambia de pestaña sería repetir una misma decisión varias veces en una sola sesión. Mantener el perfil activo mientras el cuidador navega entre las pestañas reduce esa fricción, y es consistente con el criterio ya usado en el documento de Historial (sección 6): "no se mezclan datos de distintos pacientes en una misma vista".

---

## 7. Mapa de navegación completo

```
Barra de navegación inferior (siempre visible salvo en Registro)
│
├── Inicio ──────────────┐
│   (selector de perfil)  │
│                         ├── [solo Home vacío] "Agregar medicamento" ──→ Registro de medicamento
│                         │
│                         ├── toca la tarjeta "Mi adherencia" ──→ pestaña Avance (período Semana)
│                         │
│                         └── toca un medicamento ──→ Detalle y Edición
│                                                            │
│                                                            └── Atrás/cerrar → regresa a la pantalla de origen
│
├── Medicamentos ────────┐
│   (selector de perfil)  │
│                         ├── "Agregar medicamento" ──→ Registro de medicamento (wizard, 4 pasos)
│                         │                                   │
│                         │                                   └── al guardar/cancelar → regresa a la pantalla de origen
│                         │
│                         └── toca un medicamento (activo o archivado) ──→ Detalle y Edición
│                                                                            (modificar, archivar, eliminar)
│
├── Calendario ──────────┐
│   (selector de perfil)  │
│                         ├── [solo Calendario vacío] botón al Registro
│                         │
│                         └── toca un día del calendario ──→ detalle del día (dentro de la misma pantalla)
│                                    │
│                                    └── toca un medicamento del detalle ──→ Detalle y Edición
│
├── Avance ──────────────┐
│   (selector de perfil)  │
│                         └── toca un medicamento del resumen por medicamento ──→ Detalle y Edición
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

- **Consistencia de posición:** la barra inferior ocupa siempre el mismo lugar y orden de pestañas; no se reordena ni se oculta salvo en el caso ya justificado del Registro (sección 5.1). Un usuario mayor que memoriza "Calendario está en el tercer botón" debe poder confiar en que eso no cambia.
- **Ícono + texto siempre visibles**, nunca solo íconos, tanto en la barra inferior como en el botón de agregar medicamento (documento 001, sección 4.2; documento 003, sección 4.2; sección 4 de este documento).
- **Nada de gestos como único mecanismo de navegación** (ej. deslizar para volver): todo cambio de pantalla debe tener también un botón visible, ya que los gestos son menos descubribles y más difíciles de ejecutar con precisión para parte de este público.
- **Retorno predecible:** salir de una pantalla contextual (Detalle/Edición, Registro) siempre regresa al punto exacto de origen, nunca a un destino genérico como "Inicio", para no desorientar al usuario sobre "dónde estaba".

---

## 9. Fuera de alcance para este documento

- Navegación específica de las funciones Premium (documento 006, sección 7) — se resolverá cuando cada función tenga su propio documento; este documento solo confirma que todas entran por Ajustes.
- Diseño visual de los íconos de la barra de navegación (forma, color exacto) — corresponde a la etapa de diseño visual.
- ~~Comportamiento de navegación ante notificaciones push~~ — **Resuelto (2026-11-28):** las acciones Tomado / Omitido / Pospuesto se resuelven desde la propia notificación, sin abrir la app. Tocar el cuerpo de la notificación abre **Inicio**: si la toma sigue vigente, aparece en la tarjeta de próxima toma; si ya venció, aparece en la lista de "Hoy" (documento 001, secciones 3 y 4.2). Contrato completo en `004-database-design.md`, sección 5.7.

---

## 10. Pendiente de definir

- Si el estado vacío del modo cuidador (perfil sin pacientes vinculados, documento 005, sección 7) afecta la visibilidad del selector de perfil en Inicio, Medicamentos, Calendario y Avance, o si el selector simplemente no aparece hasta que exista al menos un paciente vinculado.
- Si se requiere algún tipo de onboarding/tutorial inicial que explique la barra de navegación la primera vez que el usuario la ve (relacionado con el pendiente ya abierto en el documento 005, sección 7, sobre una posible secuencia de bienvenida).
- ~~A qué pantalla debe llevar una notificación push al tocarla~~ — **Resuelto:** a Inicio (sección 9).
