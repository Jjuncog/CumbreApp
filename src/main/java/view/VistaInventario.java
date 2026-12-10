package view;

import controller.Inventario;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import models.Anticaidas;
import models.HardwareConexion;
import models.Herramientas;
import models.Producto;
import models.Proteccion;

import java.util.Optional;

public class VistaInventario {

    private final Inventario inventario;

    private VBox zonaSubvista;
    private Button tabCatalogo;
    private Button tabFichas;
    private Button tabAgregar;
    private Button tabPrecio;
    private Button tabEntrada;
    private Button tabRetirar;

    public VistaInventario(Inventario inventario) {
        this.inventario = inventario;
    }

    public Node getView() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(4));

        Label titulo = new Label("Catálogo e Inventario");
        titulo.getStyleClass().add("section-title");

        tabCatalogo = new Button("1. Catálogo");
        tabFichas   = new Button("2. Fichas Técnicas");
        tabAgregar  = new Button("3. Nuevo Producto");
        tabPrecio   = new Button("4. Actualizar Precio");
        tabEntrada  = new Button("5. Entrada Unidades");
        tabRetirar  = new Button("6. Retirar Producto");

        Button[] tabs = {tabCatalogo, tabFichas, tabAgregar, tabPrecio, tabEntrada, tabRetirar};
        for (Button b : tabs) {
            b.getStyleClass().add("tab-btn");
        }

        tabCatalogo.setOnAction(e -> cambiarPestana(tabCatalogo, vistaCatalogo()));
        tabFichas.setOnAction(e -> cambiarPestana(tabFichas, vistaFichas()));
        tabAgregar.setOnAction(e -> cambiarPestana(tabAgregar, vistaAgregarProducto()));
        tabPrecio.setOnAction(e -> cambiarPestana(tabPrecio, vistaActualizarPrecio()));
        tabEntrada.setOnAction(e -> cambiarPestana(tabEntrada, vistaEntradaUnidades()));
        tabRetirar.setOnAction(e -> cambiarPestana(tabRetirar, vistaRetirarProducto()));

        HBox barraPestanas = new HBox(8, tabCatalogo, tabFichas, tabAgregar, tabPrecio, tabEntrada, tabRetirar);
        barraPestanas.setAlignment(Pos.CENTER_LEFT);

        zonaSubvista = new VBox(16);
        VBox.setVgrow(zonaSubvista, Priority.ALWAYS);
        cambiarPestana(tabCatalogo, vistaCatalogo());

        root.getChildren().addAll(titulo, barraPestanas, zonaSubvista);
        return root;
    }

    private void cambiarPestana(Button activa, Node vista) {
        Button[] tabs = {tabCatalogo, tabFichas, tabAgregar, tabPrecio, tabEntrada, tabRetirar};
        for (Button b : tabs) {
            b.getStyleClass().remove("tab-btn-active");
        }
        activa.getStyleClass().add("tab-btn-active");
        zonaSubvista.getChildren().setAll(vista);
    }

    private Node vistaCatalogo() {
        VBox box = new VBox(14);
        VBox.setVgrow(box, Priority.ALWAYS);

        TableView<Producto> tabla = new TableView<>();
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tabla, Priority.ALWAYS);

        TableColumn<Producto, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()).asObject());

        TableColumn<Producto, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));

        TableColumn<Producto, String> colCategoria = new TableColumn<>("Categoría");
        colCategoria.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategoria()));

        TableColumn<Producto, String> colPrecio = new TableColumn<>("Precio");
        colPrecio.setCellValueFactory(c -> new SimpleStringProperty(UiFactory.dinero(c.getValue().getPrecio())));

        TableColumn<Producto, Integer> colUnidades = new TableColumn<>("Unidades");
        colUnidades.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidad()).asObject());

        tabla.getColumns().addAll(colId, colNombre, colCategoria, colPrecio, colUnidades);

        Producto[] activos = inventario.listarProductos();
        ObservableList<Producto> lista = FXCollections.observableArrayList();
        for (int i = 0; i < activos.length; i++) {
            lista.add(activos[i]);
        }
        tabla.setItems(lista);

        if (activos.length == 0) {
            tabla.setPlaceholder(new Label("No hay productos registrados. Use la pestaña 3 para agregar uno."));
        }

        box.getChildren().add(tabla);
        return box;
    }

    private Node vistaFichas() {
        VBox box = new VBox(14);

        VBox cardGeneral = new VBox(10);
        cardGeneral.getStyleClass().add("card-pane");
        cardGeneral.setPadding(new Insets(16));

        Label lblGeneral = new Label("Fichas técnicas por categoría");
        lblGeneral.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        Button btnAnticaidas = new Button("Equipo Anticaídas");
        Button btnHardware   = new Button("Hardware de Conexión");
        Button btnHerram     = new Button("Herramientas Operativas");
        Button btnProteccion = new Button("Protección Personal");

        btnAnticaidas.getStyleClass().add("icon-btn");
        btnHardware.getStyleClass().add("icon-btn");
        btnHerram.getStyleClass().add("icon-btn");
        btnProteccion.getStyleClass().add("icon-btn");

        HBox filaCategorias = new HBox(10, btnAnticaidas, btnHardware, btnHerram, btnProteccion);

        TextArea areaFicha = new TextArea();
        areaFicha.setEditable(false);
        areaFicha.setWrapText(true);
        areaFicha.setPrefRowCount(5);

        Producto refAnticaidas = new Anticaidas(0, "Ref", 1, 0, true);
        Producto refHardware   = new HardwareConexion(0, "Ref", 1, 0, true);
        Producto refHerram     = new Herramientas(0, "Ref", 1, 0, true);
        Producto refProteccion = new Proteccion(0, "Ref", 1, 0, true);

        btnAnticaidas.setOnAction(e -> areaFicha.setText(refAnticaidas.fichaTecnica()));
        btnHardware.setOnAction(e -> areaFicha.setText(refHardware.fichaTecnica()));
        btnHerram.setOnAction(e -> areaFicha.setText(refHerram.fichaTecnica()));
        btnProteccion.setOnAction(e -> areaFicha.setText(refProteccion.fichaTecnica()));

        cardGeneral.getChildren().addAll(lblGeneral, filaCategorias);

        VBox cardProducto = new VBox(10);
        cardProducto.getStyleClass().add("card-pane");
        cardProducto.setPadding(new Insets(16));

        Label lblProd = new Label("Ficha técnica de un producto por ID");
        lblProd.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        TextField txtId = new TextField();
        txtId.setPromptText("ID del producto (ej. 1001)");
        txtId.setMaxWidth(220);

        Button btnBuscar = new Button("Consultar Ficha");
        btnBuscar.getStyleClass().add("danger-btn");

        HBox filaId = new HBox(10, txtId, btnBuscar);
        filaId.setAlignment(Pos.CENTER_LEFT);

        btnBuscar.setOnAction(e -> {
            try {
                int id = Integer.parseInt(txtId.getText().trim());
                Producto p = inventario.buscarProducto(id);
                if (p == null) {
                    UiFactory.mostrarError("No encontrado", "No existe un producto con ID " + id + ".");
                    return;
                }
                String info = p.getNombre() + " (ID " + p.getId() + ")"
                        + (p.isActivo() ? "" : " [RETIRADO]") + "\n"
                        + "Categoría: " + p.getCategoria() + "\n"
                        + "Precio: " + UiFactory.dinero(p.getPrecio()) + " | Unidades: " + p.getCantidad() + "\n"
                        + p.fichaTecnica();
                areaFicha.setText(info);
            } catch (NumberFormatException ex) {
                UiFactory.mostrarError("ID inválido", "Ingrese un número entero válido.");
            }
        });

        cardProducto.getChildren().addAll(lblProd, filaId);
        box.getChildren().addAll(cardGeneral, cardProducto, areaFicha);
        return box;
    }

    private Node vistaAgregarProducto() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card-pane");
        card.setPadding(new Insets(20));

        Label lblTitulo = new Label("Agregar Producto Nuevo");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        ComboBox<String> comboCategoria = new ComboBox<>();
        comboCategoria.getItems().addAll(Producto.CATEGORIAS);
        comboCategoria.setPromptText("Seleccione categoría");
        comboCategoria.setMaxWidth(280);

        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Nombre del producto");
        txtNombre.setMaxWidth(280);

        TextField txtPrecio = new TextField();
        txtPrecio.setPromptText("Precio unitario");
        txtPrecio.setMaxWidth(280);

        TextField txtCantidad = new TextField();
        txtCantidad.setPromptText("Unidades iniciales");
        txtCantidad.setMaxWidth(280);

        Button btnGuardar = new Button("Guardar Producto");
        btnGuardar.getStyleClass().add("danger-btn");

        btnGuardar.setOnAction(e -> {
            String categoria = comboCategoria.getValue();
            if (categoria == null) {
                UiFactory.mostrarError("Categoría requerida", "Seleccione una categoría.");
                return;
            }
            try {
                String nombre = txtNombre.getText().trim();
                int precio = Integer.parseInt(txtPrecio.getText().trim());
                int cantidad = Integer.parseInt(txtCantidad.getText().trim());

                Producto nuevo = inventario.agregarProducto(categoria, nombre, precio, cantidad);
                comboCategoria.setValue(null);
                txtNombre.clear();
                txtPrecio.clear();
                txtCantidad.clear();
                UiFactory.mostrarInfo("Producto agregado", "Se agregó '" + nuevo.getNombre() + "' con ID " + nuevo.getId() + ".");
            } catch (NumberFormatException ex) {
                UiFactory.mostrarError("Datos inválidos", "Precio y unidades deben ser números enteros.");
            } catch (RuntimeException ex) {
                UiFactory.mostrarError("Error al guardar", ex.getMessage());
            }
        });

        card.getChildren().addAll(lblTitulo, comboCategoria, txtNombre, txtPrecio, txtCantidad, btnGuardar);
        return card;
    }

    private Node vistaActualizarPrecio() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card-pane");
        card.setPadding(new Insets(20));

        Label lblTitulo = new Label("Actualizar Precio de Producto");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField txtId = new TextField();
        txtId.setPromptText("ID del producto");
        txtId.setMaxWidth(260);

        TextField txtPrecio = new TextField();
        txtPrecio.setPromptText("Nuevo precio");
        txtPrecio.setMaxWidth(260);

        Button btnActualizar = new Button("Actualizar Precio");
        btnActualizar.getStyleClass().add("danger-btn");

        btnActualizar.setOnAction(e -> {
            try {
                int id = Integer.parseInt(txtId.getText().trim());
                int precio = Integer.parseInt(txtPrecio.getText().trim());
                Producto p = inventario.actualizarPrecio(id, precio);
                txtId.clear();
                txtPrecio.clear();
                UiFactory.mostrarInfo("Precio actualizado", "Precio de " + p.getNombre() + " actualizado a " + UiFactory.dinero(p.getPrecio()) + ".");
            } catch (NumberFormatException ex) {
                UiFactory.mostrarError("Datos inválidos", "Ingrese números enteros válidos.");
            } catch (RuntimeException ex) {
                UiFactory.mostrarError("Error al actualizar", ex.getMessage());
            }
        });

        card.getChildren().addAll(lblTitulo, txtId, txtPrecio, btnActualizar);
        return card;
    }

    private Node vistaEntradaUnidades() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card-pane");
        card.setPadding(new Insets(20));

        Label lblTitulo = new Label("Registrar Entrada de Unidades");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField txtId = new TextField();
        txtId.setPromptText("ID del producto");
        txtId.setMaxWidth(260);

        TextField txtCantidad = new TextField();
        txtCantidad.setPromptText("Unidades que ingresan");
        txtCantidad.setMaxWidth(260);

        Button btnRegistrar = new Button("Registrar Entrada");
        btnRegistrar.getStyleClass().add("danger-btn");

        btnRegistrar.setOnAction(e -> {
            try {
                int id = Integer.parseInt(txtId.getText().trim());
                int cantidad = Integer.parseInt(txtCantidad.getText().trim());
                Producto p = inventario.agregarUnidades(id, cantidad);
                txtId.clear();
                txtCantidad.clear();
                UiFactory.mostrarInfo("Stock actualizado", "Stock de " + p.getNombre() + ": " + p.getCantidad() + " unidades.");
            } catch (NumberFormatException ex) {
                UiFactory.mostrarError("Datos inválidos", "Ingrese números enteros válidos.");
            } catch (RuntimeException ex) {
                UiFactory.mostrarError("Error al registrar", ex.getMessage());
            }
        });

        card.getChildren().addAll(lblTitulo, txtId, txtCantidad, btnRegistrar);
        return card;
    }

    private Node vistaRetirarProducto() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card-pane");
        card.setPadding(new Insets(20));

        Label lblTitulo = new Label("Retirar Producto del Catálogo");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField txtId = new TextField();
        txtId.setPromptText("ID del producto a retirar");
        txtId.setMaxWidth(260);

        Button btnRetirar = new Button("Retirar Producto");
        btnRetirar.getStyleClass().add("danger-btn");

        btnRetirar.setOnAction(e -> {
            try {
                int id = Integer.parseInt(txtId.getText().trim());
                Producto buscado = inventario.buscarProducto(id);
                if (buscado == null) {
                    UiFactory.mostrarError("No encontrado", "No existe un producto con ID " + id + ".");
                    return;
                }

                Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
                confirm.setTitle("Confirmar retiro");
                confirm.setHeaderText("Retirar " + buscado.getNombre());
                confirm.setContentText("El producto ya no se podrá vender ni prestar. ¿Confirma?");
                Optional<ButtonType> resp = confirm.showAndWait();

                if (resp.isPresent() && resp.get() == ButtonType.OK) {
                    Producto retirado = inventario.retirarProducto(id);
                    txtId.clear();
                    UiFactory.mostrarInfo("Producto retirado", retirado.getNombre() + " fue retirado del catálogo.");
                }
            } catch (NumberFormatException ex) {
                UiFactory.mostrarError("ID inválido", "Ingrese un número entero válido.");
            } catch (RuntimeException ex) {
                UiFactory.mostrarError("Error al retirar", ex.getMessage());
            }
        });

        card.getChildren().addAll(lblTitulo, txtId, btnRetirar);
        return card;
    }
}
