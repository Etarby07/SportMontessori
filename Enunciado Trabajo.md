# Proyecto de Desarrollo de Interfaces: SportMontessori – Gestión de un Centro Deportivo

## 1. Descripción y Objetivos

El objetivo de este proyecto es desarrollar **SportMontessori**, una aplicación de escritorio en Java Swing orientada a la gestión diaria de un pequeño gimnasio. La aplicación permitirá administrar los socios, controlar las reservas de actividades dirigidas y visualizar estadísticas de uso mediante gráficos personalizados y animaciones.

## 2. Especificaciones Funcionales (Pantallas Obligatorias)

La aplicación se estructurará en una ventana principal (`JFrame`) con una barra de menú (`JMenuBar`) y un panel de pestañas (`JTabbedPane`) que contendrá las cuatro pantallas siguientes:

### Ventana 1: Gestión de socios
- **Formulario de datos:** Campos para introducir nombre, apellidos, teléfono, edad y tipo de cuota (por ejemplo: Básica, Completa, Estudiante).
- **Operaciones CRUD:** Botones para dar de alta, modificar y eliminar socios.
- **Visualización:** Todos los socios registrados se mostrarán en un `JTable`. Al seleccionar una fila de la tabla, los datos deberán cargarse en el formulario para facilitar su edición o borrado.
- **Validaciones:** No se permitirán campos obligatorios vacíos ni socios duplicados (por ejemplo, comprobando el teléfono o el nombre completo).

### Ventana 2: Actividades y reservas
- **Catálogo de actividades:** Listado precargado de actividades del centro (como Yoga, Spinning, Pilates, CrossFit, etc.), cada una con un aforo máximo definido.
- **Formulario de reserva:** Permitirá seleccionar un socio existente, la actividad deseada, el día de la semana y el número de plazas a reservar.
- **Control de aforo:** El sistema debe impedir cualquier reserva que supere las plazas disponibles para esa actividad y notificarlo mediante `JOptionPane`.

### Ventana 3: Gráficas
- **Gráfico personalizado con `Graphics2D`:** Panel que dibuje dinámicamente los datos de reservas eligiendo una de las dos opciones siguientes:
  - **Opción A – Gráfico de líneas y puntos:** Muestra la evolución del número de reservas por día de la semana (de lunes a domingo), uniendo los puntos de cada día con segmentos.
  - **Opción B – Gráfico de barras horizontales:** Muestra el ranking de reservas por actividad mediante barras horizontales etiquetadas con el nombre de cada disciplina y su total.
- **Actualización en tiempo real:** El gráfico deberá repintarse automáticamente cada vez que se registre o elimine una reserva en la pestaña anterior.

### Ventana 4: Ocupación
- **Barra de progreso personalizada:** Panel que permita seleccionar una actividad y muestre su porcentaje de ocupación mediante una barra vertical animada con `Timer`.
- **Indicador visual de estado:** El color de la barra deberá cambiar dinámicamente en función del porcentaje de ocupación (por ejemplo: verde para ocupación baja, amarillo/naranja para media y rojo para alta o completa).

## 3. Entrega y Evaluación

1. **Entrega del proyecto:**
   - Se deberá entregar el proyecto completo exportado desde Eclipse.
   - El nombre del proyecto y de tu gimnasio tiene que ser `sport` y tu apellido (por ejemplo, `sportSanz`).
   - Tienes que añadir también una breve memoria en PDF con capturas de pantalla de cada pestaña.
   - Como es un trabajo que dura 2 semanas, mínimo para aprobar también serían necesarios un mínimo de 7 commits en el repositorio que uses (Git).
2. **Defensa y verificación de autoría:**
   - El proyecto se defenderá de forma individual en caso de duda.
   - Durante la evaluación, el profesor solicitará realizar una pequeña modificación en vivo sobre el código entregado.
   - El uso de herramientas de IA como apoyo está permitido, pero el alumno debe comprender y saber explicar cada línea del código entregado. Si durante la defensa no es capaz de justificar la estructura del programa o realizar la modificación solicitada en el tiempo establecido, la calificación del proyecto será de 0 puntos.