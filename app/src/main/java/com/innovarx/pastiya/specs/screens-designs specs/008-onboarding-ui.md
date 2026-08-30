# PastiYa — UI de Bienvenida y Onboarding (Primer Uso)

Guía de referencia para la secuencia que ve un usuario la primera vez que abre la app, antes de llegar al Home. Resuelve un pendiente abierto en el documento 005 (sección 6: "si existe una secuencia de bienvenida/onboarding antes de llegar al Home vacío") y en el documento 007 (sección 10).

---

## 1. Objetivo de la pantalla

Recibir al usuario en su primera apertura de la app con dos momentos distintos y consecutivos:

1. **Splash screen**: una pantalla breve y no interactiva con el ícono de la app animado, mientras la app termina de cargar.
2. **Captura de perfil inicial**: una pantalla interactiva donde se le pide el nombre (obligatorio) y la edad (opcional).

**Por qué se documentan juntos aunque sean elementos distintos:** ambos ocurren en secuencia, una sola vez, antes de que el usuario vea cualquier otra pantalla de la app. Aunque tienen propósitos y reglas de diseño diferentes (ver secciones 2 y 3), conviene describir todo el recorrido del primer uso en un solo lugar para que quede claro dónde termina uno y empieza el otro.

---

## 2. Splash screen (ícono animado)

### Contenido
- Ícono de la app, con una animación breve (ej. aparición suave, o un pequeño movimiento del ícono).
- Sin texto adicional, sin botones, sin posibilidad de interacción.

### Comportamiento
- Duración corta y fija (referencia: 1–2 segundos), independientemente de cuánto tarde la app en cargar en segundo plano.
- No requiere ninguna acción del usuario — es una transición automática hacia la pantalla de captura de perfil (sección 3).

**Por qué debe ser corta y no interactiva:** el splash no le está pidiendo nada al usuario, solo comunica identidad de marca mientras la app se prepara. Cualquier retraso perceptible aquí se siente como que "la app está lenta", incluso si técnicamente está cargando algo necesario. Mantenerlo breve y automático evita que el usuario tenga la sensación de estar esperando sin saber por qué.

**Por qué no incluir texto ni instrucciones en esta pantalla:** el splash no es el lugar para explicar la app o pedir datos — eso corresponde a la pantalla de captura de perfil que sigue. Mezclar ambos propósitos alargaría innecesariamente una pantalla que, por definición, debe pasar rápido.

---

## 3. Captura de perfil inicial

Pantalla interactiva que sigue inmediatamente después del splash, la primera vez que el usuario abre la app.

### 3.1 Contenido
- **Mensaje breve de bienvenida** (ej. "Bienvenido a PastiYa" o similar), en texto grande y alto contraste, consistente con el resto de la app (documento de especificaciones, sección 3.3).
- **Campo de nombre** (texto libre, obligatorio).
- **Campo de edad** (numérico, opcional, claramente marcado como tal, ej. con la etiqueta "Edad (opcional)").
- **Botón principal** para continuar (ej. "Continuar" o "Empezar").

### 3.2 Por qué el nombre es obligatorio y la edad no

El nombre tiene un uso inmediato y visible en la app: es el que aparece en el saludo personalizado del Home (documento 001, sección 1) y en la sección "Cuenta y perfil" de Ajustes (documento 006, sección 4). Sin él, el saludo del Home no podría funcionar como está definido, así que pedirlo aquí es indispensable, no un capricho de onboarding.

La edad, en cambio, no tiene todavía un uso funcional definido en el MVP — ninguno de los documentos existentes (Home, Registro, Historial, Detalle, Ajustes) la usa para adaptar contenido o comportamiento. Pedirla como obligatoria sin que la app haga algo visible con ella generaría fricción injustificada, especialmente para un público que ya tiene menor tolerancia a formularios largos (documento de Registro, sección 1). Se deja como opcional para no bloquear el avance de nadie que prefiera no compartirla, dejando la puerta abierta a que a futuro se use (ej. para ajustar el tono de las notificaciones, o justificar el tamaño de fuente sugerido por defecto).

### 3.3 Validaciones
- No se puede avanzar sin el campo de nombre lleno.
- El botón "Continuar" permanece habilitado independientemente de si se llenó la edad o no.

### 3.4 Consideraciones de diseño
- Texto grande y alto contraste, igual que el resto de la app.
- Área táctil amplia (mínimo ~48dp) para el campo de edad y el botón de continuar, ya que son los primeros elementos interactivos que el usuario toca en la app — deben ser fáciles de usar desde el primer contacto, sin margen para errores de precisión.
- Un solo campo obligatorio (nombre) y uno opcional (edad) — sin agregar más campos en esta pantalla, para no convertir el primer contacto con la app en un formulario largo.

---

## 4. Transición al Home

Al tocar "Continuar", el usuario llega directo al **Home en su estado vacío** (documento 005, sección 2), ya con su nombre disponible para el saludo personalizado ("Hola, María").

- No hay pantallas intermedias entre la captura de perfil y el Home vacío.
- No se requiere ningún mensaje adicional de confirmación — el propio Home, ya mostrando el saludo con el nombre recién capturado, es la primera señal de que la app reconoció los datos.

**Por qué no agregar pasos adicionales entre esta pantalla y el Home:** el mismo criterio ya aplicado en el documento 005 (sección 4) para el paso de "primer registro completado" aplica aquí — cada pantalla adicional de confirmación es fricción sin necesidad real. El usuario ya completó lo mínimo indispensable (su nombre); mostrarle de inmediato su Home, aunque esté vacío, es más claro que interponer otra pantalla de transición.

---

## 5. Comportamiento en aperturas posteriores

- Esta secuencia (splash de bienvenida + captura de perfil) ocurre **una sola vez**, en la primera apertura de la app.
- En aperturas posteriores, la app muestra el splash normal (sin la captura de perfil) y entra directo al Home, con el contenido que corresponda según el estado del usuario en ese momento (vacío o con medicamentos ya registrados, documento 005).

**Por qué distinguir un splash "de bienvenida" de un splash "normal":** aunque ambos se ven similares (ícono animado, pantalla breve), el splash de aperturas posteriores no necesita explicarle nada al usuario — ya conoce la app. Repetir la captura de nombre y edad en cada apertura sería una interrupción injustificada; por eso ese paso queda reservado exclusivamente al primer uso.

---

## 6. Fuera de alcance para este documento

- Carrusel explicativo de funciones de la app (pantallas tipo "así funciona PastiYa" antes de la captura de perfil) — no está definido si el MVP lo incluye; este documento asume que la secuencia va directo de splash a captura de nombre/edad, sin pasos explicativos intermedios.
- Creación de cuenta o autenticación (correo, contraseña, inicio de sesión con proveedores externos) — se asume que ocurre en un punto separado del flujo (antes o después de esta secuencia), no definido en este documento.
- Configuración de accesibilidad (tamaño de fuente, alto contraste) durante el onboarding — hoy vive únicamente en Ajustes (documento 006, sección 3); no se define aquí si debería ofrecerse también en este primer contacto.

---

## 7. Pendiente de definir

- Si se debe ofrecer la posibilidad de saltar directamente el onboarding y llegar al Home vacío sin nombre (y qué mostraría el saludo en ese caso).
- Si la edad, una vez que tenga un uso funcional definido, debería poder solicitarse más adelante (ej. desde Ajustes) a quienes la omitieron en el onboarding.
- Relación exacta entre esta secuencia y el flujo de creación de cuenta/autenticación, una vez que ese flujo se documente.
- Si el splash "normal" de aperturas posteriores (sección 5) debe tener la misma duración que el de bienvenida, o si puede ser aún más breve al no tener que preparar la transición hacia la captura de perfil.
