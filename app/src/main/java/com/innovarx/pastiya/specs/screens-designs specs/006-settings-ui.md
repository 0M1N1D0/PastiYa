# PastiYa — UI de Ajustes

Guía de referencia para la implementación de la pantalla de Ajustes, accesible desde el ítem "Más" de la barra de navegación (documento 007-navigation-ui.md, sección 3).

---

## 1. Objetivo de la pantalla

Centralizar todas las opciones de configuración de la app que no forman parte del flujo diario de registrar y confirmar medicamentos: accesibilidad, cuenta, perfiles vinculados, notificaciones y — a futuro — las funciones Premium. Es la pantalla que permite que la app se adapte al usuario, en vez de que el usuario se adapte a la app.

**Por qué es especialmente relevante para el público objetivo:** dado que una parte importante de los usuarios son adultos mayores, la opción de ajustar el tamaño de fuente y el contraste no es un detalle secundario — puede ser la diferencia entre poder usar la app o no. Por eso esta pantalla no se trata como un simple menú técnico, sino como parte central de la accesibilidad de PastiYa.

---

## 2. Estructura general: lista organizada por secciones

Al igual que el resto de la app, se prioriza claridad sobre densidad. La pantalla se presenta como una **lista simple agrupada en bloques**, no como un panel con múltiples controles visibles a la vez.

| Sección | Contenido |
|---|---|
| **Accesibilidad** | Tamaño de fuente, alto contraste, lectura en voz alta, idioma de la app |
| **Cuenta y perfil** | Nombre, foto de perfil, datos personales |
| **Modo cuidador** | Perfiles vinculados, invitar/gestionar pacientes |
| **Notificaciones y recordatorios** | Sonido, vibración, comportamiento de "Pospuesto" |
| **Suscripción** | Estado del plan, funciones Premium (espacio reservado) |
| **Legal y soporte** | Disclaimer médico, ayuda, versión de la app |

**Por qué agrupar en bloques y no mostrar todos los controles sueltos:** una lista de opciones sin agrupar obliga al usuario a leer cada ítem para entender a qué categoría pertenece. Agrupar por sección, con un encabezado claro, permite que el usuario ubique de un vistazo el bloque que le interesa (ej. "quiero letra más grande" → va directo a "Accesibilidad") sin tener que leer toda la pantalla.

---

## 3. Sección: Accesibilidad

### 3.1 Tamaño de fuente
- Selector con **2 niveles**: "Normal" y "Adulto mayor" (escala 1.3x, `003-design.md`, secciones 5.1 y 5.2), no un control deslizante libre.
- Cada opción se muestra con una **vista previa del mismo texto** en el tamaño correspondiente, para que el usuario vea el resultado antes de aplicarlo (ej. cada opción del selector ya está escrita en su propio tamaño de fuente).
- El cambio se aplica de inmediato a toda la app al seleccionarlo, sin necesidad de un botón adicional de "Guardar" ni de reiniciar la app.

**Por qué niveles fijos y no un control deslizante:** un slider libre requiere más precisión motriz y no comunica de forma clara "qué tan grande es grande" hasta soltarlo. Opciones fijas con vista previa directa eliminan la incertidumbre — el usuario ve exactamente el tamaño antes de elegirlo, y puede compararlas entre sí en la misma pantalla.

**Por qué aplicar el cambio de inmediato:** el usuario necesita confirmar que el tamaño elegido realmente resuelve su problema de lectura; si tuviera que guardar y salir para verlo, tendría que repetir el proceso varias veces por prueba y error.

### 3.2 Alto contraste
- Interruptor simple (activado/desactivado).
- Descripción breve de qué hace (ej. "Aumenta el contraste de colores para facilitar la lectura").
- Paleta y reglas de qué cambia exactamente al activarlo: `003-design.md`, sección 4.1.

### 3.3 Lectura en voz alta de notificaciones
- Interruptor simple (activado/desactivado), correspondiente a la funcionalidad de accesibilidad ya definida en especificaciones (sección 3.3).
- Nota breve aclarando que esto lee en voz alta el contenido de la notificación de recordatorio al recibirla.

**Por qué estas tres opciones van juntas y primero en la lista:** las tres responden directamente al mismo objetivo — que la app sea utilizable — y agruparlas al inicio de la pantalla asegura que sean lo primero que encuentra un usuario que entra a Ajustes por primera vez buscando ayuda para leer o escuchar mejor la app.

### 3.4 Idioma de la app
- Selector con **2 opciones fijas**: "Español" y "English" — no una lista extensa de idiomas/regiones, consistente con el alcance de `002-arquitectura.md` (sección 5), que solo contempla `values-es/strings.xml` y `values-en/strings.xml`.
- Una tercera opción, **"Usar idioma del dispositivo"**, es el valor por defecto en una instalación nueva: la app arranca reflejando el idioma del sistema operativo (si es español o inglés; cualquier otro idioma del sistema cae a español, idioma base del proyecto) sin que el usuario tenga que elegir nada en el onboarding.
- El cambio se aplica de inmediato a toda la app al seleccionarlo, igual que el tamaño de fuente (sección 3.1) — sin un botón adicional de "Guardar".

**Por qué vive en Accesibilidad y no en una sección propia:** igual que el tamaño de fuente y el contraste, elegir el idioma es ajustar la app a una necesidad de comprensión del usuario, no una preferencia de cuenta — encaja en el mismo objetivo de la sección ("que la app se adapte al usuario") y evita crear una sección de una sola fila.

**Por qué ofrecer "Usar idioma del dispositivo" además de las dos explícitas:** la mayoría de los usuarios nunca necesita abrir este selector porque el idioma de su sistema ya es el correcto; forzar una elección manual en el onboarding (`008-onboarding-ui.md`) añadiría un paso innecesario para el caso común. El selector solo se usa para el caso minoritario — alguien que quiere la app en un idioma distinto al de su sistema (ej. practicar inglés, o un dispositivo compartido en otro idioma).

---

## 4. Sección: Cuenta y perfil

- Nombre del usuario (editable) — usado en el saludo personalizado del Home (documento 001-home-page-ui, sección 1).
- Foto de perfil (opcional).

**Por qué no hay correo ni "cerrar sesión" en el MVP:** el MVP no tiene backend ni sistema de cuentas — `user_profile` vive solo en Room, local al dispositivo (`002-arquitectura.md`, sección 6; `004-database-design.md`, sección 5.1), y `008-onboarding-ui.md` (sección 6) deja la autenticación explícitamente fuera de su flujo. No hay credenciales ni sesión de las que cerrar sesión: esta sección se limita a los datos de perfil que sí existen hoy (nombre, foto). Correo/contraseña y "cerrar sesión" solo tendrían sentido si el modo cuidador (Premium, Fase 2) introduce cuentas con backend — en ese caso, esta sección se ampliaría entonces, no antes.

---

## 5. Sección: Modo cuidador — `[Fase 2 · Premium]`

`001-PastiYa_Especificaciones.md` (sección 3.2) clasifica el modo cuidador como Premium; requiere el backend descrito en `002-arquitectura.md` (sección 6), que no existe en el MVP. Esta sección se especifica en detalle desde ahora para reservar su lugar en la pantalla, no para construirse en el MVP.

- Lista de perfiles/pacientes vinculados a la cuenta (si el usuario tiene el modo cuidador activo).
- Acción para **vincular un nuevo paciente** (ej. mediante código de invitación o correo).
- Acción para **desvincular** un perfil ya vinculado, con confirmación explícita dado que afecta el acceso a los datos de esa persona.

**Por qué esta sección vive en Ajustes y no en el Home:** vincular o desvincular un paciente es una acción de configuración poco frecuente, distinta de alternar entre perfiles ya vinculados (que sí ocurre a diario y por eso vive como selector fijo en Home e Historial, según el documento 007-navigation-ui.md, sección 6). Separar "elegir de quién veo los datos hoy" de "administrar qué perfiles tengo vinculados" evita mezclar una acción cotidiana con una de configuración.

---

## 6. Sección: Notificaciones y recordatorios

- Sonido de la notificación (selector simple, no una biblioteca extensa de tonos).
- Vibración (activado/desactivado).
- Tiempo de repetición si la notificación no se atiende (ej. "repetir cada 5 minutos hasta confirmar"), relacionado con el requerimiento de notificaciones persistentes (especificaciones, sección 2.3). Valor por defecto: **5 minutos**. La repetición es independiente del margen de gracia de la toma (1 minuto, `004-database-design.md` sección 3.6): aunque la toma ya se haya registrado como omitida (vencida), la notificación sigue repitiéndose. Se detiene cuando el usuario responde, cuando llega la siguiente toma del mismo medicamento o cuando termina el día. Un cambio aquí aplica a los recordatorios que se programen desde ese momento; los ya programados conservan el valor anterior (sección 5.7 del mismo documento).
- Duración por defecto de "Pospuesto" al confirmarlo desde la tarjeta de próxima toma (ej. "posponer 15 minutos").

**Por qué exponer estas opciones y no dejarlas fijas en el sistema:** el comportamiento de la notificación persistente es parte central del valor de la app (que el recordatorio no se ignore fácilmente), pero cada usuario tiene un umbral distinto de cuántas repeticiones tolera antes de sentirse invadido; dar control sobre esto reduce el riesgo de que el usuario desactive las notificaciones por completo desde el sistema operativo como única forma de silenciarlas.

---

## 7. Sección: Suscripción (espacio reservado para Premium)

Esta sección no se detalla a fondo en este documento, ya que las funciones Premium (especificaciones, secciones 3.1 a 3.5) aún no tienen documento propio. Se define únicamente su lugar dentro de Ajustes, para que la navegación no deba rediseñarse cuando esas funciones se implementen.

### Contenido previsto
- Estado del plan actual (gratuito / Premium).
- Botón para suscribirse o gestionar la suscripción.
- Enlaces de acceso a configuración específica de cada función Premium una vez implementada, por ejemplo:
  - Control de inventario y umbral de aviso de recompra.
  - Fuente de datos usada para detección de interacciones.
  - Formato y frecuencia del reporte exportable en PDF.
  - Widgets disponibles para la pantalla de inicio del sistema.
  - Vinculación con Wear OS.
  - Permisos y configuración de recordatorios geolocalizados.

**Por qué reservar el espacio aquí en vez de esperar al documento Premium para decidir dónde va:** si cada función Premium llegara sin un lugar predefinido, existiría el riesgo de que cada una termine en un sitio distinto de la app (una en Ajustes, otra en el Home, otra en el Historial), generando una navegación inconsistente. Definir desde ahora que **todo lo Premium entra por esta sección** da un criterio único que se puede aplicar sin importar cuántas funciones se agreguen después.

---

## 8. Sección: Legal y soporte

- **Disclaimer médico** siempre accesible desde aquí (especificaciones, sección 4): recordatorio de que la app no reemplaza el criterio médico ni recomienda dosis o cambios de medicación.
- Enlace a ayuda / preguntas frecuentes.
- Términos y condiciones, política de privacidad.
- Número de versión de la app.

**Por qué el disclaimer médico vive también en Ajustes:** aunque pueda aparecer en otros puntos de la app (ej. junto a alertas de interacciones cuando esa función exista), tener un lugar fijo y siempre accesible en Ajustes garantiza que el usuario pueda consultarlo en cualquier momento, no solo cuando aparece de forma contextual.

---

## 9. Consideraciones de diseño

- Toda la pantalla hereda el tamaño de fuente y contraste que el propio usuario configure aquí — es decir, la sección de Accesibilidad se aplica también a sí misma en tiempo real.
- Interruptores (switches) y selectores con área táctil amplia (mínimo ~48dp), consistente con el resto de la app.
- Ninguna acción destructiva (ej. desvincular un paciente) debe ejecutarse sin una confirmación explícita.

---

## 10. Fuera de alcance para este documento

- Detalle funcional completo de cada función Premium (inventario, interacciones, reportes, estadísticas, Wear OS, geolocalización) — se definirá en el documento propio de cada una; aquí solo se reserva su ubicación.
- Flujo de pago o gestión de método de pago para la suscripción Premium — corresponde a un documento de facturación/suscripción aparte.
- Diseño visual definitivo de los selectores de tamaño de fuente y contraste (colores, tipografía exacta) — corresponde a la etapa de diseño visual.

---

## 11. Pendiente de definir

- Si el nivel de tamaño de fuente elegido se sincroniza con la nube junto con el resto del perfil, o si es una preferencia local por dispositivo.
- Si "Alto contraste" es independiente del tema claro/oscuro del sistema operativo, o si depende de él.
- Si el modo cuidador permite que cada perfil vinculado tenga su propio tamaño de fuente/accesibilidad al ser consultado por el cuidador, o si la configuración de accesibilidad es siempre la del dispositivo/cuenta que está viendo la app en ese momento.
- Si el idioma elegido (sección 3.4) es por dispositivo o se sincroniza con el resto del perfil — misma pregunta abierta que la del punto anterior para el resto de Accesibilidad, y sujeta a la misma respuesta cuando se resuelva.
