# CumbreApp - Sistema de Gestión

Este repositorio contiene el código fuente de CumbreApp, un aplicativo desarrollado en Java para la empresa Cumbre Colombia. El sistema está diseñado para optimizar el control, inventario y seguimiento de los préstamos y ventas de equipos de seguridad para trabajo en alturas.

## Alcance del Proyecto

- **Gestión de Inventario:** Control de disponibilidad, estado, fichas técnicas y actualización de existencias de los equipos de seguridad en tiempo real.
- **Control de Préstamos:** Registro de asignación de elementos a clientes, gestionando tiempos de entrega y validación de stock.
- **Devoluciones e Historial:** Seguimiento de entregas pendientes, procesamiento de devoluciones y registro detallado de los movimientos durante la jornada.
- **Ventas y Cierre de Jornada:** Registro de ventas con actualización automática de existencias y balance general al finalizar el día.
- **Interfaz Gráfica (JavaFX):** Aplicación de escritorio modular con pantalla de carga (*Splash Screen*), navegación lateral y soporte dinámico para Modo Oscuro y Modo Claro.

## Integrantes del Grupo

| Nombre Completo | Documento | Correo Electrónico |
| :--- | :--- | :--- |
| Julian Camilo Zamora Escobar | TI 1013123929 | jzamorae@unal.edu.co |
| María José Infante Avellaneda | CC 1000574372 | mainfantea@unal.edu.co |
| Juan David Cuvides Garzon | CC 1013101334 | jcuvides@unal.edu.co |
| Juan Sebastian Junco Gonzalez | TI 1031817684 | jjuncog@unal.edu.co |
| Sara Alejandra Calderón Santafé | CC 1034662634 | sacalderons@unal.edu.co |
| Andrés Felipe Romero Aguiar | TI 1076742013 | aromeroag@unal.edu.co |

## Estado del Proyecto

El proyecto se encuentra actualmente en su **Entrega 3**. Durante esta fase se migró el aplicativo hacia una interfaz gráfica de escritorio desarrollada en **JavaFX** y gestionada con **Maven**, manteniendo organizada la arquitectura del código en los paquetes `app`, `comp`, `controller`, `models`, `view` (vistas gráficas en JavaFX) y `view_consola` (vistas de referencia de la entrega anterior). Actualmente permite navegar entre los módulos de inventario, ventas, préstamos y cierre de jornada, alternando dinámicamente entre tema oscuro y tema claro.

## Instrucciones de Ejecución

La aplicación cuenta con una interfaz gráfica desarrollada en **JavaFX** cuyas dependencias se gestionan mediante **Apache Maven**.

> **Nota importante:** No ejecute `Main.java` directamente con el botón clásico de *Run* de Java sin antes cargar Maven, ya que el proyecto requiere las librerías de JavaFX (`JavaFX runtime components are missing`).

### Requisitos Previos
- **Java Development Kit (JDK):** Versión 17 o superior.
- **Apache Maven:** Integrado en IntelliJ IDEA (o instalado en el sistema).
- **Git:** Para la clonación del repositorio (opcional si se descarga el código comprimido en `.zip`).

### Opción 1: Ejecución desde el Entorno de Desarrollo (IntelliJ IDEA - Recomendado)

1. Clone el repositorio en su entorno local ejecutando el siguiente comando:
   ```bash
   git clone https://github.com/Jjuncog/CumbreApp
   ```
2. Abra la carpeta raíz del proyecto (`CumbreApp`, donde se encuentra el archivo `pom.xml`) en **IntelliJ IDEA**.
3. **Descargar las dependencias de JavaFX con Maven:**
   - Abra la pestaña **Maven** ubicada en el panel lateral derecho del IDE (ícono con la letra `m`).
   - Haga clic en el botón **Reload All Maven Projects** (ícono de dos flechas circulares) y espere a que se descarguen todas las dependencias de JavaFX definidas en el `pom.xml`.
   - Verifique en **File > Project Structure > Project** que esté seleccionado un **JDK 17** o superior.
4. **Ejecutar el programa desde Maven:**
   - En la misma pestaña **Maven** de la derecha, despliegue las carpetas: `CumbreApp` ➔ `Plugins` ➔ `javafx`.
   - Haga doble clic sobre **`javafx:run`**.
5. Se abrirá automáticamente la pantalla de carga y la ventana principal de **CumbreApp**.

### Opción 2: Ejecución desde la Terminal (con Maven)

Si requiere compilar y ejecutar el proyecto directamente desde la consola sin usar la interfaz del IDE:

1. Abra una terminal y ubíquese en el directorio raíz del proyecto (donde está el archivo `pom.xml`).
2. Ejecute el siguiente comando para descargar las dependencias y lanzar la aplicación JavaFX:
   ```bash
   mvn clean javafx:run
   ```

### Solución rápida de problemas
- **No cargan las imágenes o estilos (`styles.css`):** Asegúrese de que la carpeta `src/main/resources` esté marcada como *Resources Root* en IntelliJ (clic derecho sobre `resources` ➔ **Mark Directory as > Resources Root**) y vuelva a recargar Maven.
