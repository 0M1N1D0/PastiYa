# PastiYa — Especificaciones y Requerimientos

App de recordatorio de medicamentos para Android, desarrollada en **Kotlin + Jetpack Compose**.

---

## 1. Descripción general

PastiYa ayuda a los usuarios a no olvidar la toma de sus medicamentos, y ofrece a cuidadores y familiares visibilidad sobre la adherencia al tratamiento de las personas a su cargo.

**Público objetivo principal:**
- Personas con tratamientos crónicos o multi-medicamento
- Adultos mayores
- Cuidadores y familiares de pacientes

---

## 2. Producto Mínimo Viable (MVP)

Estas funcionalidades son indispensables para el lanzamiento inicial. Sin ellas, la app no cumple su propósito básico.

### 2.1 Registro de medicamentos
- Nombre del medicamento
- Dosis y forma (pastilla, jarabe, inyección, gotas, etc.)
- Foto opcional del medicamento o de la caja, para identificación visual rápida
- **Corrección posterior:** cualquier dato de un medicamento ya registrado (nombre, dosis, forma, foto, notas, horario, fechas de tratamiento) se puede editar después del alta, por si el usuario se equivocó o necesita actualizarlo. Las fechas de creación y de última modificación son internas, las gestiona la app y no son editables.
- **Eliminación completa:** un registro se puede eliminar por completo, junto con su historial de tomas, para el caso en que se haya dado de alta por error.

### 2.2 Horarios y frecuencia flexible
- Horarios fijos (ej. cada 8 horas, 1 vez al día)
- Patrones irregulares: días alternos, solo entre semana, N veces por semana
- Modalidad "según sea necesario" (PRN)

### 2.3 Notificaciones persistentes
- Alertas que no se descarten fácilmente (a diferencia de una notificación estándar)
- Deben mantenerse visibles/repetirse hasta que el usuario responda, aunque la toma ya se haya registrado como omitida por falta de respuesta. Como tope, se retiran al llegar la siguiente toma del mismo medicamento o al terminar el día (ver `004-database-design.md`, secciones 3.6 y 5.7)

### 2.4 Confirmación de toma
- Botones de acción rápida: **Tomado** / **Omitido** / **Pospuesto**
- Accesibles directamente desde la notificación ("Pospuesto" no se ofrece si la toma ya se pospuso 3 veces o ya venció; contrato completo en `004-database-design.md`, sección 5.7)
- Si el usuario no responde dentro de un breve margen de gracia tras la hora programada, la toma se registra automáticamente como omitida; aun así, sigue pudiendo confirmarse después si el usuario la toma tarde (ver `004-database-design.md`, sección 3.6).

### 2.5 Historial de adherencia
- Vista de calendario con estado diario (completo, parcial, en curso, omitido)
- Resumen de avance con números simples: porcentaje de adherencia semanal y mensual, racha de días completos y adherencia por medicamento (pestaña "Avance", `010-progress-ui.md`). No incluye gráficas de tendencias ni el reporte en PDF, que siguen siendo Premium (secciones 3.1 y 3.5)
- Visibilidad clara para el usuario o su cuidador

---

## 3. Funcionalidades Premium

Estas funcionalidades están pensadas para el modelo de suscripción. Se agrupan aquí tanto las de valor añadido como las originalmente clasificadas como premium, ya que en conjunto conforman la propuesta de pago.

### 3.1 Gestión avanzada de tratamiento
- **Control de inventario**: cálculo automático de pastillas restantes según tomas registradas, con aviso de recompra anticipado
- **Detección de interacciones básicas**: alerta de interacciones conocidas entre medicamentos registrados (requiere fuente de datos confiable, ej. RxNorm o base de datos equivalente en español)
- **Reporte exportable para el médico**: generación de PDF con historial de adherencia

### 3.2 Modo cuidador
- Vinculación de cuentas entre paciente y familiar/cuidador
- Alertas al cuidador si una dosis no se confirma en un tiempo determinado
- Gestión de **perfiles múltiples**: un cuidador puede administrar medicamentos de varias personas desde una sola cuenta

### 3.3 Accesibilidad
- Notificaciones con lectura en voz alta
- Modo de texto grande y alto contraste, orientado a adultos mayores

### 3.4 Nube y respaldo
- Sincronización en la nube
- Respaldo de historial ante cambio de dispositivo

### 3.5 Estadísticas y extensiones
- Gráficas de tendencias de adherencia (por mes, por medicamento). Se suman a la pestaña "Avance", que en el MVP solo muestra números (sección 2.5)
- Widgets personalizables
- Integración con Wear OS para confirmar toma desde el smartwatch
- Recordatorios geolocalizados (ej. aviso al salir de casa si olvidó llevar el medicamento)

---

## 4. Consideraciones importantes

> **Disclaimer médico:** La app organiza y recuerda tomas, pero **no debe recomendar dosis, cambios de medicación ni sustituir criterio médico**. Cualquier función de interacciones o alertas debe presentarse como informativa, con fuentes verificadas, y con disclaimer legal visible.

---

## 5. Stack técnico propuesto

| Componente | Tecnología |
|---|---|
| UI | Kotlin + Jetpack Compose |
| Notificaciones | WorkManager / AlarmManager |
| Base de datos local | Room |
| Sincronización en la nube | Firebase / backend propio (a definir) |
| Exportación de reportes | Generación de PDF on-device |
| Wearables | Wear OS API |

---

## 6. Próximos pasos sugeridos

1. Diseñar el modelo de base de datos (medicamentos, horarios, historial, perfiles)
2. Definir flujo de pantallas (UX) para el MVP
3. Validar el modo cuidador como diferenciador de negocio
4. Evaluar fuentes de datos para interacciones medicamentosas
