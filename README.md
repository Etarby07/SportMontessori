# sportSanz - Gestión de Centro Deportivo

Aplicación de escritorio desarrollada en **Java Swing** para la gestión diaria de un gimnasio: administración de socios, reservas de actividades dirigidas con control de aforo en tiempo real, visualización gráfica de estadísticas y ambientación musical integrada.

## Instalación y ejecución rápida (< 5 minutos)

### 1. Clonar el repositorio

```bash
git clone https://github.com/Etarby07/SportMontessori.git
cd SportMontessori
```

### 2. Ejecutar desde terminal (sin IDE)

```bash
mkdir -p bin
javac -encoding UTF-8 -d bin -sourcepath src src/app/*.java src/modelo/*.java src/vista/*.java src/utils/*.java
java -cp bin app.Main
```

*(Nota: ejecutar siempre desde la carpeta raíz del proyecto para que las rutas relativas de `audios/` y `res/` se carguen correctamente).*

### 3. Abrir en Eclipse

1. Abre Eclipse y selecciona como **Workspace** la carpeta padre del proyecto (nunca la carpeta del proyecto directamente).
2. Ve a **File > Import... > General > Existing Projects into Workspace** y pulsa **Next**.
3. Selecciona la carpeta raíz del repositorio, deja **desmarcada** la casilla *Copy projects into workspace* y pulsa **Finish**.
4. *(Opcional)* Si el JDK aparece desvinculado: clic derecho en el proyecto > **Properties > Java Build Path > Libraries** > edita `JRE System Library` a **Workspace default JRE**.
5. Ejecuta `src/app/Main.java` con clic derecho > **Run As > Java Application**.

### 4. Abrir en IntelliJ IDEA

1. Abre IntelliJ IDEA y pulsa **Open**, seleccionando directamente la carpeta raíz del repositorio.
2. Si `src` no aparece marcada como carpeta de código fuente: clic derecho sobre `src` > **Mark Directory as > Sources Root**.
3. Ve a **File > Project Structure... > Project**, selecciona tu **SDK** de Java instalado y pulsa **OK**.
4. Abre `src/app/Main.java` y pulsa el botón **Run** (`Shift + F10`).

## Estructura del proyecto

El proyecto sigue una arquitectura modular separando los datos, la interfaz gráfica, las utilidades y los recursos multimedia:

- `src/app/`: Punto de entrada de la aplicación (`Main.java`), encargado de iniciar la interfaz en el hilo de eventos de Swing (`SwingUtilities.invokeLater`).
- `src/modelo/`: Clases de dominio del centro deportivo (`Socio`, `Actividad`, `Reserva`).
- `src/vista/`: Ventana principal (`Ventana` con `JTabbedPane`, `ChangeListener` y mini-reproductor inferior) y los cuatro paneles funcionales (`PanelSocios`, `PanelReservas`, `PanelGraficas`, `PanelOcupacion`).
- `src/utils/`: Clases auxiliares estáticas reutilizables en toda la interfaz:
    - `Avisos`: Centralización de cuadros de diálogo (`JOptionPane`) de información, advertencia, error y confirmación.
    - `Colores`: Paleta corporativa RGB centralizada para botones, fondos, barras y umbrales.
    - `Musiquita`: Reproducción en bucle de pistas `.wav` mediante `javax.sound.sampled.Clip`, metadatos de canciones y letras.
- `audios/` y `res/`: Pistas de audio ambiental (`.wav`) y carátulas asociadas a cada pestaña.

## Funcionalidades

1. **Gestión de socios (`PanelSocios`):**
    - Formulario de alta, modificación y baja (CRUD) con campos de nombre, apellidos, teléfono, edad y tipo de cuota (`Básica`, `Completa`, `Estudiante`).
    - Tabla (`JTable` no editable directamente) sincronizada: al seleccionar una fila se cargan los datos en el formulario para editar o eliminar.
    - Validación de campos vacíos, formato numérico de edad (> 0) y control de duplicados por teléfono o nombre completo mediante `utils.Avisos`.

2. **Actividades y reservas (`PanelReservas`):**
    - Catálogo precargado de actividades (`Yoga`, `Spinning`, `Pilates`, `CrossFit`, `Boxeo`) con su aforo máximo definido.
    - Registro y cancelación de reservas vinculando socio, actividad, día de la semana (Lunes a Domingo) y número de plazas.
    - Actualización automática del desplegable de socios al cambiar de pestaña y bloqueo de reservas que superen el aforo disponible en ese día.

3. **Gráficas (`PanelGraficas` con `Graphics2D`):**
    - Lienzo personalizado (`paintComponent` con `RenderingHints.KEY_ANTIALIASING`) que calcula el total semanal de plazas reservadas por actividad y dibuja barras horizontales escaladas proporcionalmente respecto a la actividad con mayor demanda.

4. **Ocupación en tiempo real (`PanelOcupacion` con `Timer`):**
    - Selector de actividad y día de la semana con barra de progreso vertical animada suavemente mediante `javax.swing.Timer` (cada 15 ms).
    - Cambio dinámico de color según el porcentaje de ocupación: **verde** (< 50%), **naranja** (50%–80%) y **rojo** (> 80%).

5. **Mini-reproductor ambiental integrado:**
    - Barra inferior (`BorderLayout.SOUTH`) que cambia automáticamente de pista `.wav` y carátula al navegar entre pestañas, muestra el título y artista extraídos del nombre de archivo, permite silenciar el audio y abre vistas emergentes con el significado y la letra completa de cada tema al pulsar sobre la carátula.

## Plan de desarrollo (Hitos y commits)

- [x] **Paso 1:** Creación del proyecto `sportSanz`, estructura de paquetes (`app`, `modelo`, `vista`, `utils`) y ventana principal con pestañas.
- [x] **Paso 2:** Diseño de la pestaña de Socios, tabla `JTable` sincronizada y selección de filas.
- [x] **Paso 3:** Lógica CRUD de socios, validaciones de campos/duplicados y centralización de diálogos en `utils.Avisos`.
- [x] **Paso 4:** Catálogo de actividades, formulario de reservas y control de aforo por actividad y día.
- [x] **Paso 5:** Implementación del panel de gráficas con `Graphics2D` y repintado dinámico al cambiar de pestaña.
- [x] **Paso 6:** Barra vertical animada de ocupación con `javax.swing.Timer` y cambio de colores por umbral.
- [x] **Paso 7:** Integración del mini-reproductor ambiental (`Musiquita`), pruebas generales, refactorización de utilidades y memoria PDF.