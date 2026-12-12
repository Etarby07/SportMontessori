# sportSanz - Gestión de Centro Deportivo

Aplicación de escritorio desarrollada en **Java Swing** para la gestión diaria de un gimnasio (socios, reservas de actividades dirigidas y visualización gráfica de estadísticas).

## Instalación y ejecución rápida (< 5 minutos)

### 1. Clonar el repositorio

```bash
git clone https://github.com/Etarby07/SportMontessori.git
cd "Sports Montessori"
```

### 2. Ejecutar desde terminal (sin IDE)

```bash
mkdir -p bin
javac -d bin -sourcepath src src/**/*.java
java -cp bin Main
```

*(Nota: sustituye `Main` por el paquete y nombre exacto de tu clase principal si está dentro de un paquete, por ejemplo `view.MainFrame`).*

### 3. Abrir en Eclipse

1. Abre Eclipse y selecciona como **Workspace** la carpeta padre del proyecto (nunca la carpeta del proyecto directamente).
2. Ve a **File > Import... > General > Existing Projects into Workspace** y pulsa **Next**.
3. Selecciona la carpeta raíz del repositorio, deja **desmarcada** la casilla *Copy projects into workspace* y pulsa **Finish**.
4. *(Opcional)* Si el JDK aparece desvinculado: clic derecho en el proyecto > **Properties > Java Build Path > Libraries** > edita `JRE System Library` a **Workspace default JRE**.
5. Ejecuta la clase principal con clic derecho > **Run As > Java Application**.

### 4. Abrir en IntelliJ IDEA

1. Abre IntelliJ IDEA y pulsa **Open**, seleccionando directamente la carpeta raíz del repositorio.
2. Si `src` no aparece marcada como carpeta de código fuente: clic derecho sobre `src` > **Mark Directory as > Sources Root**.
3. Ve a **File > Project Structure... > Project**, selecciona tu **SDK** de Java instalado y pulsa **OK**.
4. Abre la clase principal y pulsa el botón **Run** (`Shift + F10`).

## Estructura del proyecto

El proyecto está organizado separando los datos de la interfaz gráfica:

- `model/`: Clases base de datos (`Socio`, `Actividad`, `Reserva`).
- `view/`: Ventana principal (`MainFrame` con `JMenuBar` y `JTabbedPane`) y los paneles de cada pestaña.
- `ui/`: Componentes gráficos personalizados (`PanelGraficas` con `Graphics2D` y `PanelOcupacion` con `javax.swing.Timer`).

## Funcionalidades por pestaña

1. **Gestión de socios:**
  - Formulario de alta, edición y baja (CRUD) con campos de nombre, apellidos, teléfono, edad y tipo de cuota (`Básica`, `Completa`, `Estudiante`).
  - Tabla (`JTable`) sincronizada: al hacer clic en una fila se cargan los datos en el formulario.
  - Validación de campos vacíos, formato numérico de edad y control de duplicados por teléfono o nombre completo.

2. **Actividades y reservas:**
  - Listado precargado de actividades con su aforo máximo definido.
  - Registro de reservas vinculando socio, actividad, día de la semana (Lunes a Domingo) y número de plazas.
  - Control de aforo antes de confirmar la reserva con avisos mediante `JOptionPane`.

3. **Gráficas (`Graphics2D`):**
  - Dibujo dinámico de estadísticas de reservas (barras horizontales por actividad / evolución por día) usando `paintComponent`.
  - Repintado automático en tiempo real al crear o eliminar reservas.

4. **Ocupación (`Timer`):**
  - Selector de actividad con barra de progreso vertical animada mediante `javax.swing.Timer`.
  - Cambio dinámico de color según el porcentaje de ocupación (verde < 50%, naranja 50%–80%, rojo > 80%).

## Plan de desarrollo (Hitos y commits)

- [ ] **Paso 1:** Creación del proyecto `sportSanz`, modelos (`Socio`, `Actividad`, `Reserva`) y ventana principal con pestañas.
- [ ] **Paso 2:** Diseño de la pestaña de Socios, tabla `JTable` y selección de filas.
- [ ] **Paso 3:** Lógica CRUD de socios y validaciones de campos/duplicados.
- [ ] **Paso 4:** Catálogo de actividades, formulario de reservas y control de aforo.
- [ ] **Paso 5:** Implementación del panel de gráficas con `Graphics2D` y actualización automática.
- [ ] **Paso 6:** Barra vertical animada de ocupación con `Timer` y cambio de colores por umbral.
- [ ] **Paso 7:** Pruebas generales, corrección de errores y preparación de la memoria PDF.