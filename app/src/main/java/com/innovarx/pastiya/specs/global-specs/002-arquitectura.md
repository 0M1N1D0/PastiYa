# 002 — Arquitectura

## PastiYa — Documento de Arquitectura de Software

---

## 1. Propósito del documento

El documento de especificaciones inicial (`PastiYa_Especificaciones.md`) define el stack técnico a un nivel general. Este documento tiene como propósito **profundizar en la arquitectura de software** que regirá el desarrollo de la aplicación: cómo se organiza el código, cómo se comunican sus capas, y qué principios de diseño se respetarán durante todo el ciclo de vida del proyecto.

Definir esto de manera explícita, y no solo mencionar tecnologías, es importante porque la arquitectura es lo que determina qué tan fácil (o difícil) será mantener, probar y escalar la app a medida que se agreguen las funcionalidades premium descritas en el documento de requerimientos.

---

## 2. Principios rectores

El proyecto se desarrollará respetando en todo momento los siguientes principios de diseño:

- **MVVM (Model-View-ViewModel)**: patrón de presentación que separa la lógica de UI del estado y la lógica de negocio.
- **Principio de responsabilidad única (SRP)**: cada clase, función o módulo debe tener una única razón para cambiar.
- **Clean Architecture (Arquitectura Limpia)**: separación en capas con dependencias que apuntan siempre hacia adentro (hacia el dominio), nunca al revés.

Estos tres principios no son independientes entre sí: MVVM resuelve la organización de la capa de presentación, SRP es el principio que hace que esa separación tenga sentido a nivel de clase, y Clean Architecture es el marco que organiza todo el proyecto en capas con responsabilidades bien delimitadas. Juntos garantizan que el código sea testeable, que los cambios de UI no afecten la lógica de negocio, y que la lógica de negocio no dependa de detalles de implementación como Room o Retrofit.

---

## 3. Stack tecnológico y justificación

| Componente | Tecnología | Justificación |
|---|---|---|
| UI | Kotlin + Jetpack Compose | Toolkit declarativo moderno, recomendado por Google, con integración nativa con `ViewModel` y `State`, lo que facilita MVVM sin código de más (boilerplate). |
| Persistencia local | Room | Abstracción sobre SQLite con verificación de queries en tiempo de compilación, ideal para datos estructurados como medicamentos, horarios e historial. |
| Inyección de dependencias | Hilt | Estándar recomendado por Google para Android, construido sobre Dagger. Reduce el código repetitivo de DI manual y se integra directamente con `ViewModel`, `WorkManager` y componentes de Android. |
| Internacionalización | `strings.xml` | Mecanismo nativo de Android para literales de texto, necesario para separar el contenido textual del código y habilitar traducciones sin recompilar lógica. |
| Backend (modo cuidador) | API REST con FastAPI | Necesario únicamente para las funcionalidades que requieren sincronización entre cuentas (paciente-cuidador). FastAPI se elige por su tipado con Pydantic, generación automática de documentación (OpenAPI/Swagger) y buen rendimiento para una API relativamente ligera. |
| Notificaciones | WorkManager / AlarmManager | Ya definido en el documento de requerimientos; se mantiene por su capacidad de programar tareas persistentes incluso si la app no está en primer plano. |

---

## 4. Inyección de dependencias con Hilt

Se utilizará **Hilt** como framework de inyección de dependencias en todo el proyecto.

**Por qué es necesario:**
- Desacopla la creación de objetos (repositorios, casos de uso, bases de datos) de las clases que los consumen (ViewModels, Composables).
- Facilita las pruebas unitarias, ya que permite sustituir implementaciones reales por *mocks* o *fakes* sin modificar las clases consumidoras.
- Sin un contenedor de DI, cada `ViewModel` tendría que construir manualmente sus dependencias (por ejemplo, el repositorio de Room), lo que rompería el principio de responsabilidad única al mezclar "cómo se construye algo" con "qué hace ese algo".

**Convenciones:**
- Cada `feature` contará con su propio módulo de Hilt (`FeatureNameModule.kt`) donde se declaren los *bindings* de sus repositorios e implementaciones.
- Las dependencias verdaderamente transversales (por ejemplo, la instancia de la base de datos Room, el cliente HTTP, o `SharedPreferences`) se proveerán desde módulos ubicados en `core/di`.

---

## 5. Manejo de literales de texto (`strings.xml`)

Todo literal de texto visible para el usuario **debe** declararse en `strings.xml` y nunca escribirse directamente ("hardcodeado") dentro de un Composable o una clase Kotlin.

**Por qué:**
- Permite habilitar traducciones (por ejemplo, español e inglés) sin tocar la lógica de la aplicación, únicamente agregando los archivos `strings.xml` correspondientes por región/idioma (`values-en/strings.xml`, `values-es/strings.xml`, etc.).
- Centraliza el contenido textual, lo que facilita revisiones de copywriting o cambios de tono sin necesidad de que un desarrollador edite código fuente.
- Es un requisito indirecto del punto de accesibilidad mencionado en el documento de especificaciones (lectura en voz alta), ya que el sistema de *TalkBack* de Android depende de que los textos estén correctamente declarados como recursos, y no embebidos como texto plano en imágenes o *strings* dinámicos mal gestionados.

Cada `feature` tendrá su propio archivo de recursos de strings cuando el volumen de literales lo justifique, evitando así un único archivo monolítico difícil de mantener a medida que la app crezca.

El cambio manual de idioma (español/inglés), por encima del idioma del dispositivo que se usa por defecto, se expone al usuario en Ajustes y se persiste junto al resto de sus preferencias (`006-settings-ui.md`, sección 3.4; `004-database-design.md`, sección 5.8, campo `app_settings.app_language`).

---

## 6. Backend para el modo cuidador

El MVP de PastiYa **no requiere backend**, ya que toda la información puede residir localmente en el dispositivo mediante Room. El backend se vuelve necesario únicamente cuando se habilita el **modo cuidador**, ya que ahí sí existe una necesidad real de sincronizar datos entre dos o más cuentas (paciente y cuidador) que no comparten el mismo dispositivo.

**Diseño propuesto:**
- Se expondrá una **API REST** desarrollada en **FastAPI**, consumida por la app Android mediante un cliente HTTP (Retrofit u Ktor Client).
- La API será responsable de: vinculación de cuentas paciente-cuidador, sincronización de historial de adherencia, y el disparo de alertas al cuidador cuando una dosis no se confirme a tiempo.
- El almacenamiento local (Room) seguirá siendo la fuente principal de datos para el uso *offline-first* de la app; el backend actúa como capa de sincronización, no como reemplazo de Room.

**Por qué esta separación:**
- Mantener la app funcional sin conexión a internet es un requisito implícito para el público objetivo (adultos mayores, tratamientos crónicos), donde no se puede depender de conectividad constante.
- Aislar el backend a una sola responsabilidad (sincronización entre cuentas) evita construir infraestructura innecesaria para funciones que no la requieren, respetando así el mismo principio de responsabilidad única a nivel de sistema, no solo de clase.

---

## 7. Estructura del proyecto: *Package by Feature*

El proyecto se organizará bajo el patrón **package by feature**, en contraposición al tradicional *package by layer* (donde todo el código se agrupa en paquetes globales como `viewmodels/`, `repositories/`, `models/`).

**Por qué package by feature y no package by layer:**
- Facilita la navegación del código: para trabajar en "gestión de medicamentos", todo el código relevante está en un mismo lugar, en lugar de estar disperso en carpetas globales.
- Reduce el acoplamiento entre funcionalidades no relacionadas, ya que cada feature es, en la práctica, un módulo semi-independiente.
- Escala mejor a medida que se agregan las funcionalidades premium (inventario, interacciones, modo cuidador, estadísticas), porque cada una se añade como una carpeta nueva sin tocar las existentes.

### 7.1 Estructura general propuesta

```
com.innovarx.pastiya/
│
├── core/
│   ├── di/                  # Módulos Hilt transversales (DB, network, etc.)
│   ├── database/            # Configuración de Room (RoomDatabase, migraciones)
│   ├── network/             # Cliente HTTP, interceptores, configuración base de la API
│   ├── ui/                  # Componentes Composable reutilizables (botones, tarjetas, temas)
│   ├── notifications/       # Lógica común de WorkManager/AlarmManager
│   └── utils/                # Extensiones y utilidades generales
│
├── feature_medications/
│   ├── data/
│   │   ├── local/           # DAOs y entidades Room
│   │   ├── remote/          # (si aplica) DTOs y servicios remotos
│   │   └── repository/      # Implementación del repositorio
│   ├── domain/
│   │   ├── model/           # Modelos de dominio (independientes de Room/Retrofit)
│   │   ├── repository/      # Interfaces de repositorio (contratos)
│   │   └── usecase/         # Casos de uso (lógica de negocio)
│   └── presentation/
│       ├── ui/               # Composables de la feature
│       └── viewmodel/        # ViewModels
│
├── feature_reminders/
│   ├── data/
│   ├── domain/
│   └── presentation/
│
├── feature_adherence_history/
│   ├── data/
│   ├── domain/
│   └── presentation/
│
├── feature_profile/               # user_profile (MVP, 004-database-design.md sección 5.1)
│   ├── data/
│   ├── domain/
│   └── presentation/
│
├── feature_settings/              # app_settings (MVP, 004-database-design.md sección 5.8)
│   ├── data/
│   ├── domain/
│   └── presentation/
│
├── feature_caregiver_mode/       # Premium — requiere backend
│   ├── data/
│   ├── domain/
│   └── presentation/
│
└── MainActivity.kt / PastiYaApp.kt
```

### 7.2 Capas dentro de cada feature (Clean Architecture)

Cada feature está compuesta por tres capas, coherentes con Clean Architecture, donde **las dependencias siempre apuntan hacia el dominio**:

- **`domain/`** — Capa más interna. Contiene los modelos de negocio puros (sin anotaciones de Room ni Retrofit), las interfaces de repositorio (contratos) y los casos de uso. No conoce ni depende de Android, Room, ni de ninguna librería externa. Es la capa que contiene las reglas de negocio y, por lo tanto, la más importante de proteger frente a cambios tecnológicos externos.
- **`data/`** — Implementa las interfaces definidas en `domain/`. Aquí viven los DAOs de Room, los servicios remotos (si la feature los requiere) y las implementaciones concretas de los repositorios, que traducen entre los modelos de datos (entidades Room, DTOs) y los modelos de dominio.
- **`presentation/`** — Capa más externa. Contiene los `ViewModel` (que consumen los casos de uso del dominio, nunca directamente el repositorio o el DAO) y los Composables de Jetpack Compose, siguiendo el patrón MVVM.

**Por qué esta separación en tres capas:**
- Permite reemplazar la fuente de datos (por ejemplo, migrar de Room a otra solución, o agregar sincronización remota) sin tocar la lógica de negocio ni la UI, ya que ambas dependen de interfaces (`domain/repository/`) y no de implementaciones concretas.
- Habilita pruebas unitarias reales de la lógica de negocio (`domain/usecase/`) sin necesidad de una base de datos ni de un emulador Android.
- Refuerza el principio de responsabilidad única: un `ViewModel` solo orquesta estado de UI y llama casos de uso; un caso de uso solo ejecuta una regla de negocio; un repositorio solo decide de dónde obtener o dónde guardar datos.

### 7.3 El directorio `core`

El directorio `core` alberga todo aquello que es **transversal a múltiples features**, es decir, código que no pertenece exclusivamente a una funcionalidad de negocio sino que es infraestructura o utilidades compartidas: configuración de Room, módulos de Hilt globales, componentes de UI reutilizables (botones, tipografía, colores del tema), utilidades comunes y la configuración base de red.

**Por qué separar `core` de las features:**
- Evita duplicar código de infraestructura en cada feature (por ejemplo, no se declara una instancia de `RoomDatabase` por cada feature, sino una sola en `core/database`).
- Marca una distinción clara entre "lo que es lógica de negocio de una funcionalidad específica" y "lo que es infraestructura de soporte", lo cual ayuda a mantener el bajo acoplamiento entre features: ninguna feature debería depender directamente de otra, pero todas pueden depender de `core`.

---

## 8. Flujo de dependencias (resumen visual)

```
presentation  →  domain  ←  data
   (UI/VM)      (reglas)   (Room / API)
```

La capa `domain` no depende de nada externo; tanto `presentation` como `data` dependen de `domain`, nunca al revés. Esta dirección de dependencias es la esencia de Clean Architecture y es lo que permite que el dominio de la aplicación (las reglas sobre cómo funciona la adherencia a tratamientos) permanezca estable incluso si cambian los detalles de implementación técnica (Room, FastAPI, Compose).

---

## 9. Próximos pasos relacionados con arquitectura

1. Definir las entidades de Room y su mapeo a modelos de dominio para `feature_medications`.
2. Definir el contrato (interfaces) de los casos de uso principales del MVP.
3. Establecer la convención de nombres de módulos Hilt por feature.
4. Diseñar el esquema inicial de la API REST en FastAPI (endpoints de vinculación paciente-cuidador y sincronización de historial).
5. Definir la estrategia de manejo de errores y estados de carga (`Result`, `sealed class UiState`) consistente entre features.
