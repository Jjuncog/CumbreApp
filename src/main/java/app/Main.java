package app;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import view.*;
import comp.ExcelManager;
import comp.ProductosExcel;
import comp.VentasExcel;
import controller.Inventario;
import controller.Ventas;
import java.nio.file.Path;
import comp.PrestamosExcel;
import controller.FinalizarDia;
import controller.Prestamos;

import java.io.InputStream;
import java.util.Objects;

public class Main extends Application {

    private Stage mainStage;
    private Scene mainScene;
    private BorderPane rootLayout;
    private VBox sideMenu;
    private StackPane contentArea;
    private Label headerTitleLabel;
    private ImageView headerLogoView;

    private boolean isDarkMode = true;
    private boolean isSidebarOpen = true;

    // Logos
    private Image splashLogoOscuro; // Logo completo para la pantalla de carga
    private Image menuLogoOscuro;   // Triángulo blanco para fondo oscuro y barra de tareas
    private Image menuLogoClaro;    // Triángulo negro para fondo claro
    private Inventario inventarioController;
    private Ventas ventasController;
    private Prestamos prestamosController;
    private FinalizarDia finalizarDiaController;
    
    @Override
    public void start(Stage primaryStage) {
        this.mainStage = primaryStage;
        cargarImagenes();
        mostrarSplashScreen();
    }

    private void cargarImagenes() {
        splashLogoOscuro = cargarImagen("/images/logo_cumbre_oscuro.png");
        menuLogoOscuro   = cargarImagen("/images/logo_menu_oscuro.png");
        menuLogoClaro    = cargarImagen("/images/logo_menu_claro.png");
    }

    private Image cargarImagen(String ruta) {
        try (InputStream is = getClass().getResourceAsStream(ruta)) {
            if (is != null) {
                return new Image(is);
            } else {
                System.err.println("No se encontró la imagen en: " + ruta);
            }
        } catch (Exception e) {
            System.err.println("Error cargando imagen " + ruta + ": " + e.getMessage());
        }
        return null;
    }

    private void mostrarSplashScreen() {
        Stage splashStage = new Stage(StageStyle.TRANSPARENT);

        StackPane splashRoot = new StackPane();
        splashRoot.setStyle("-fx-background-color: #000000; -fx-background-radius: 16; -fx-border-color: #27272a; -fx-border-radius: 16; -fx-border-width: 1.5;");
        splashRoot.setPrefSize(520, 320);

        VBox box = new VBox(18);
        box.setAlignment(Pos.CENTER);

        if (splashLogoOscuro != null) {
            ImageView logoView = new ImageView(splashLogoOscuro);
            logoView.setFitWidth(360);
            logoView.setPreserveRatio(true);
            logoView.setSmooth(true);
            box.getChildren().add(logoView);
        } else {
            Label fallback = new Label("CUMBRE APP");
            fallback.setStyle("-fx-text-fill: #f7be57; -fx-font-size: 32px; -fx-font-weight: bold;");
            box.getChildren().add(fallback);
        }

        Label loadingLbl = new Label("Iniciando sistema de gestión...");
        loadingLbl.setStyle("-fx-text-fill: #a1a1aa; -fx-font-size: 13px;");
        box.getChildren().add(loadingLbl);

        splashRoot.getChildren().add(box);

        Scene splashScene = new Scene(splashRoot);
        splashScene.setFill(javafx.scene.paint.Color.TRANSPARENT);
        splashStage.setScene(splashScene);

        // Ícono blanco en barra de tareas
        if (menuLogoOscuro != null) {
            splashStage.getIcons().add(menuLogoOscuro);
        }

        splashStage.centerOnScreen();
        splashStage.show();

        FadeTransition fadeIn = new FadeTransition(Duration.millis(500), splashRoot);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.play();

        PauseTransition delay = new PauseTransition(Duration.seconds(2.0));
        delay.setOnFinished(e -> {
            FadeTransition fadeOut = new FadeTransition(Duration.millis(400), splashRoot);
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setOnFinished(ev -> {
                splashStage.close();
                iniciarVentanaPrincipal();
            });
            fadeOut.play();
        });
        delay.play();
    }

    private void iniciarVentanaPrincipal() {
        Path rutaExcel = Path.of("Data", "cumbreApp.xlsx");
        ExcelManager excelManager = new ExcelManager(rutaExcel);
        ProductosExcel productosExcel = new ProductosExcel(excelManager);
        VentasExcel ventasExcel = new VentasExcel(excelManager);
        inventarioController = new Inventario(productosExcel);
        ventasController = new Ventas(inventarioController, ventasExcel);

        PrestamosExcel prestamosExcel = new PrestamosExcel(excelManager);
        prestamosController = new Prestamos(inventarioController, prestamosExcel);
        finalizarDiaController = new FinalizarDia(ventasController, prestamosController);
        
        rootLayout = new BorderPane();
        rootLayout.getStyleClass().addAll("root-pane", "dark-theme");

        // --- TOP BAR (HEADER) ---
        HBox topBar = new HBox(14);
        topBar.getStyleClass().add("top-bar");
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10, 20, 10, 16));

        // Botón Hamburguesa
        Button btnToggleSidebar = new Button("☰");
        btnToggleSidebar.getStyleClass().add("icon-btn");
        btnToggleSidebar.setOnAction(e -> toggleSidebar());

        // Contenedor centrado para el isotipo (triángulo) en la esquina superior izquierda
        StackPane logoContainer = new StackPane();
        logoContainer.setAlignment(Pos.CENTER);
        logoContainer.setPrefSize(38, 38);
        logoContainer.setMinSize(38, 38);

        headerLogoView = new ImageView();
        headerLogoView.setFitHeight(32);
        headerLogoView.setFitWidth(32);
        headerLogoView.setPreserveRatio(true);
        headerLogoView.setSmooth(true);
        actualizarLogoHeader();
        logoContainer.getChildren().add(headerLogoView);

        // Título de sección actual
        headerTitleLabel = new Label("CUMBRE APP  |  Menú Principal");
        headerTitleLabel.getStyleClass().add("header-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Botón Cambio de Tema (Oscuro / Claro)
        Button btnTheme = new Button("☀ Modo Claro");
        btnTheme.getStyleClass().add("theme-toggle");
        btnTheme.setOnAction(e -> {
            isDarkMode = !isDarkMode;
            aplicarTema(btnTheme);
        });

        topBar.getChildren().addAll(btnToggleSidebar, logoContainer, headerTitleLabel, spacer, btnTheme);
        rootLayout.setTop(topBar);

        // --- SIDEBAR (MENÚ LATERAL IZQUIERDO) ---
        sideMenu = new VBox(8);
        sideMenu.getStyleClass().add("sidebar");
        sideMenu.setPrefWidth(285);
        sideMenu.setMinWidth(285);
        sideMenu.setPadding(new Insets(18, 14, 18, 14));

        Button navInventario = crearBotonMenu("📦  Catálogo e Inventario", () -> cambiarVista("Catálogo e Inventario", new VistaInventario(inventarioController).getView()));
        Button navVentas     = crearBotonMenu("💳  Menú de Ventas", () -> cambiarVista("Menú de Ventas", new VistaVentas(ventasController, inventarioController).getView()));
        Button navPrestamos  = crearBotonMenu("🧗  Menú de Préstamos", () -> cambiarVista("Menú de Préstamos", new VistaPrestamos(prestamosController, inventarioController).getView()));
        Button navFinalizar  = crearBotonMenu("📊  Finalizar Día", () -> cambiarVista("Finalizar Día", new VistaFinalizarDia(finalizarDiaController).getView()));

        
        Region sideSpacer = new Region();
        VBox.setVgrow(sideSpacer, Priority.ALWAYS);

        Label footerVersion = new Label("Cumbre Colombia • v1.0");
        footerVersion.getStyleClass().add("muted-label");
        footerVersion.setPadding(new Insets(0, 0, 0, 10));

        sideMenu.getChildren().addAll(navInventario, navVentas, navPrestamos, navFinalizar, sideSpacer, footerVersion);
        rootLayout.setLeft(sideMenu);

        // --- ÁREA CENTRAL DE CONTENIDO ---
        contentArea = new StackPane();
        contentArea.getStyleClass().add("content-area");
        contentArea.setPadding(new Insets(24));
        mostrarPantallaBienvenida();
        rootLayout.setCenter(contentArea);

        // --- ESCENA Y VENTANA ---
        mainScene = new Scene(rootLayout, 1220, 740);
        String cssPath = Objects.requireNonNull(getClass().getResource("/styles.css")).toExternalForm();
        mainScene.getStylesheets().add(cssPath);

        mainStage.setTitle("CumbreApp - Cumbre Colombia");
        // Ícono blanco en la barra de tareas y esquina de la ventana
        if (menuLogoOscuro != null) {
            mainStage.getIcons().clear();
            mainStage.getIcons().add(menuLogoOscuro);
        }
        mainStage.setScene(mainScene);
        mainStage.setMinWidth(950);
        mainStage.setMinHeight(620);
        mainStage.centerOnScreen();
        mainStage.show();
    }

    private Button crearBotonMenu(String texto, Runnable accion) {
        Button btn = new Button(texto);
        btn.getStyleClass().add("nav-btn");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setOnAction(e -> {
            sideMenu.getChildren().forEach(node -> node.getStyleClass().remove("nav-btn-active"));
            btn.getStyleClass().add("nav-btn-active");
            accion.run();
        });
        return btn;
    }

    private void cambiarVista(String titulo, javafx.scene.Node vista) {
        headerTitleLabel.setText("CUMBRE APP  |  " + titulo);
        contentArea.getChildren().setAll(vista);
    }

    private void mostrarPantallaBienvenida() {
        VBox welcomeCard = new VBox(14);
        welcomeCard.getStyleClass().add("card-pane");
        welcomeCard.setAlignment(Pos.CENTER);
        welcomeCard.setPadding(new Insets(40));

        Label title = new Label("Bienvenido a CumbreApp");
        title.getStyleClass().add("section-title");

        Label subtitle = new Label("Seleccione un módulo en el menú lateral izquierdo para comenzar.");
        subtitle.getStyleClass().add("muted-label");

        welcomeCard.getChildren().addAll(title, subtitle);
        contentArea.getChildren().setAll(welcomeCard);
    }

    private void toggleSidebar() {
        isSidebarOpen = !isSidebarOpen;
        if (isSidebarOpen) {
            rootLayout.setLeft(sideMenu);
        } else {
            rootLayout.setLeft(null);
        }
    }

    private void aplicarTema(Button btnTheme) {
        rootLayout.getStyleClass().removeAll("dark-theme", "light-theme");
        if (isDarkMode) {
            rootLayout.getStyleClass().add("dark-theme");
            btnTheme.setText("☀ Modo Claro");
        } else {
            rootLayout.getStyleClass().add("light-theme");
            btnTheme.setText("☾ Modo Oscuro");
        }
        actualizarLogoHeader();
    }

    private void actualizarLogoHeader() {
        if (headerLogoView == null) return;
        Image img = isDarkMode ? menuLogoOscuro : menuLogoClaro;
        if (img != null) {
            headerLogoView.setImage(img);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
