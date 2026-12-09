package view;

import controller.Inventario;
import controller.Ventas;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import models.Producto;
import models.Venta;

public class VistaVentas {

    private final Ventas ventas;
    private final Inventario inventario;

    private int idFacturaActual;
    private final ObservableList<Venta> itemsFacturaActual = FXCollections.observableArrayList();

    private VBox zonaSubvista;
    private Button tabNuevaVenta;
    private Button tabCorreccion;
    private Button tabHistorial;

    public VistaVentas(Ventas ventas, Inventario inventario) {
        this.ventas = ventas;
        this.inventario = inventario;
        this.idFacturaActual = ventas.generarNuevoIdFactura();
    }

    public Node getView() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(4));

        Label titulo = new Label("Gestión de Ventas y Facturación");
        titulo.getStyleClass().add("section-title");

        tabNuevaVenta = new Button("1. Nueva Venta");
        tabCorreccion = new Button("2. Corrección / Devolución");
        tabHistorial = new Button("3. Historial del Día");

        tabNuevaVenta.getStyleClass().add("tab-btn");
        tabCorreccion.getStyleClass().add("tab-btn");
        tabHistorial.getStyleClass().add("tab-btn");

        tabNuevaVenta.setOnAction(e -> {
            marcarPestana(tabNuevaVenta);
            zonaSubvista.getChildren().setAll(vistaNuevaVenta());
        });

        tabCorreccion.setOnAction(e -> {
            marcarPestana(tabCorreccion);
            zonaSubvista.getChildren().setAll(vistaCorreccion());
        });

        tabHistorial.setOnAction(e -> {
            marcarPestana(tabHistorial);
            zonaSubvista.getChildren().setAll(vistaHistorial());
        });

        HBox pestanas = new HBox(10, tabNuevaVenta, tabCorreccion, tabHistorial);
        pestanas.setAlignment(Pos.CENTER_LEFT);

        zonaSubvista = new VBox(16);
        VBox.setVgrow(zonaSubvista, Priority.ALWAYS);
        marcarPestana(tabNuevaVenta);
        zonaSubvista.getChildren().setAll(vistaNuevaVenta());

        root.getChildren().addAll(titulo, pestanas, zonaSubvista);
        return root;
    }

    private void marcarPestana(Button activa) {
        tabNuevaVenta.getStyleClass().remove("tab-btn-active");
        tabCorreccion.getStyleClass().remove("tab-btn-active");
        tabHistorial.getStyleClass().remove("tab-btn-active");
        activa.getStyleClass().add("tab-btn-active");
    }

    private Node vistaNuevaVenta() {
        VBox box = new VBox(16);
        VBox.setVgrow(box, Priority.ALWAYS);

        VBox formCard = new VBox(12);
        formCard.getStyleClass().add("card-pane");
        formCard.setPadding(new Insets(18));

        Label lblFactura = new Label("Factura en curso: N° " + idFacturaActual);
        lblFactura.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        ComboBox<Producto> comboProductos = new ComboBox<>();
        comboProductos.setPrefWidth(460);
        comboProductos.setPromptText("Seleccione un producto");
        cargarProductos(comboProductos);

        TextField txtCantidad = new TextField();
        txtCantidad.setPromptText("Cantidad");
        txtCantidad.setPrefWidth(95);

        Button btnRegistrar = new Button("+ Registrar Producto");
        btnRegistrar.getStyleClass().add("danger-btn");

        HBox filaCampos = new HBox(12, comboProductos, txtCantidad, btnRegistrar);
        filaCampos.setAlignment(Pos.CENTER_LEFT);

        formCard.getChildren().addAll(lblFactura, filaCampos);

        TableView<Venta> tabla = new TableView<>();
        tabla.setItems(itemsFacturaActual);
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tabla, Priority.ALWAYS);

        TableColumn<Venta, String> colProducto = new TableColumn<>("Producto");
        colProducto.setCellValueFactory(c -> new SimpleStringProperty(
                inventario.nombreProducto(c.getValue().getIdProducto())
        ));

        TableColumn<Venta, Integer> colCantidad = new TableColumn<>("Cantidad");
        colCantidad.setCellValueFactory(c -> new SimpleIntegerProperty(
                c.getValue().getCantidad()
        ).asObject());

        TableColumn<Venta, String> colSubtotal = new TableColumn<>("Subtotal");
        colSubtotal.setCellValueFactory(c -> new SimpleStringProperty(
                UiFactory.dinero(c.getValue().getValor())
        ));

        tabla.getColumns().addAll(colProducto, colCantidad, colSubtotal);

        HBox barraTotal = new HBox(16);
        barraTotal.getStyleClass().add("total-box");
        barraTotal.setPadding(new Insets(14, 20, 14, 20));
        barraTotal.setAlignment(Pos.CENTER_LEFT);

        Label lblTotal = new Label();
        lblTotal.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        actualizarTotal(lblTotal);

        Region espacio = new Region();
        HBox.setHgrow(espacio, Priority.ALWAYS);

        Button btnFinalizar = new Button("Finalizar e Imprimir Factura");
        btnFinalizar.getStyleClass().add("danger-btn");

        barraTotal.getChildren().addAll(lblTotal, espacio, btnFinalizar);

        btnRegistrar.setOnAction(e -> {
            Producto prod = comboProductos.getValue();
            if (prod == null) {
                UiFactory.mostrarError("Producto requerido", "Seleccione un producto.");
                return;
            }

            int cantidad;
            try {
                cantidad = Integer.parseInt(txtCantidad.getText().trim());
            } catch (NumberFormatException ex) {
                UiFactory.mostrarError("Cantidad inválida", "Ingrese un número entero.");
                return;
            }

            try {
                Venta registrada = ventas.registrarVenta(idFacturaActual, prod.getId(), cantidad);
                itemsFacturaActual.add(registrada);
                actualizarTotal(lblTotal);
                txtCantidad.clear();
                cargarProductos(comboProductos);
            } catch (RuntimeException ex) {
                UiFactory.mostrarError("Error al registrar venta", ex.getMessage());
            }
        });

        btnFinalizar.setOnAction(e -> {
            if (itemsFacturaActual.isEmpty()) {
                UiFactory.mostrarError("Factura vacía", "Registre al menos un producto primero.");
                return;
            }
            mostrarFactura(idFacturaActual);
            itemsFacturaActual.clear();
            idFacturaActual = ventas.generarNuevoIdFactura();
            lblFactura.setText("Factura en curso: N° " + idFacturaActual);
            actualizarTotal(lblTotal);
        });

        box.getChildren().addAll(formCard, tabla, barraTotal);
        return box;
    }

    private void cargarProductos(ComboBox<Producto> combo) {
        Producto anterior = combo.getValue();
        combo.getItems().clear();

        Producto[] activos = inventario.listarProductos();
        for (int i = 0; i < activos.length; i++) {
            combo.getItems().add(activos[i]);
        }

        combo.setConverter(new StringConverter<>() {
            @Override
            public String toString(Producto p) {
                if (p == null) return "";
                return p.getId() + " - " + p.getNombre()
                        + " (" + UiFactory.dinero(p.getPrecio()) + " | Stock: " + p.getCantidad() + ")";
            }

            @Override
            public Producto fromString(String s) {
                return null;
            }
        });

        if (anterior != null) {
            Producto actualizado = inventario.buscarProducto(anterior.getId());
            if (actualizado != null && actualizado.isActivo()) {
                combo.setValue(actualizado);
            }
        }
    }

    private void actualizarTotal(Label lblTotal) {
        long suma = 0;
        for (int i = 0; i < itemsFacturaActual.size(); i++) {
            suma += itemsFacturaActual.get(i).getValor();
        }
        lblTotal.setText("Total Factura: " + UiFactory.dinero(suma));
    }

    private void mostrarFactura(int idFactura) {
        Venta[] detalle = ventas.obtenerVentasPorFactura(idFactura);
        if (detalle.length == 0) {
            UiFactory.mostrarInfo("Factura N° " + idFactura, "No hay registros para esta factura.");
            return;
        }

        StringBuilder texto = new StringBuilder();
        texto.append("FACTURA DE VENTA N° ").append(idFactura).append("\n");
        texto.append("Fecha: ").append(detalle[0].getFecha()).append("\n");
        texto.append("--------------------------------------------\n");

        long granTotal = 0;
        for (int i = 0; i < detalle.length; i++) {
            Venta v = detalle[i];
            String nombre = inventario.nombreProducto(v.getIdProducto());
            texto.append(v.getCantidad()).append("x ").append(nombre)
                 .append(" -> ").append(UiFactory.dinero(v.getValor())).append("\n");
            granTotal += v.getValor();
        }

        texto.append("--------------------------------------------\n");
        texto.append("TOTAL A PAGAR: ").append(UiFactory.dinero(granTotal));

        UiFactory.mostrarInfo("Factura de Venta N° " + idFactura, texto.toString());
    }

    private Node vistaCorreccion() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card-pane");
        card.setPadding(new Insets(20));

        Label lblTitulo = new Label("Registrar Corrección o Devolución");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField txtIdProducto = new TextField();
        txtIdProducto.setPromptText("ID del producto");
        txtIdProducto.setMaxWidth(260);

        TextField txtCantidad = new TextField();
        txtCantidad.setPromptText("Cantidad a corregir");
        txtCantidad.setMaxWidth(260);

        Button btnCorregir = new Button("Registrar Corrección");
        btnCorregir.getStyleClass().add("danger-btn");

        btnCorregir.setOnAction(e -> {
            try {
                int idProducto = Integer.parseInt(txtIdProducto.getText().trim());
                int cantidad = Integer.parseInt(txtCantidad.getText().trim());

                Venta correccion = ventas.registrarCorreccion(idProducto, cantidad);
                txtIdProducto.clear();
                txtCantidad.clear();

                UiFactory.mostrarInfo(
                        "Corrección registrada",
                        "Se regresaron " + correccion.getCantidad() + "x "
                                + inventario.nombreProducto(correccion.getIdProducto())
                                + " (-" + UiFactory.dinero(correccion.getValor()) + ")."
                );
            } catch (NumberFormatException ex) {
                UiFactory.mostrarError("Datos inválidos", "Ingrese números enteros válidos.");
            } catch (RuntimeException ex) {
                UiFactory.mostrarError("Error al corregir", ex.getMessage());
            }
        });

        card.getChildren().addAll(lblTitulo, txtIdProducto, txtCantidad, btnCorregir);
        return card;
    }

    private Node vistaHistorial() {
        VBox box = new VBox(14);
        VBox.setVgrow(box, Priority.ALWAYS);

        TableView<Venta> tabla = new TableView<>();
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tabla, Priority.ALWAYS);

        TableColumn<Venta, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getIdVenta()).asObject());

        TableColumn<Venta, Integer> colFactura = new TableColumn<>("Factura");
        colFactura.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getIdFactura()).asObject());

        TableColumn<Venta, String> colTipo = new TableColumn<>("Tipo");
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));

        TableColumn<Venta, String> colProducto = new TableColumn<>("Producto");
        colProducto.setCellValueFactory(c -> new SimpleStringProperty(
                inventario.nombreProducto(c.getValue().getIdProducto())
        ));

        TableColumn<Venta, Integer> colCantidad = new TableColumn<>("Cantidad");
        colCantidad.setCellValueFactory(c -> new SimpleIntegerProperty(
                c.getValue().getCantidadConSigno()
        ).asObject());

        TableColumn<Venta, String> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(
                UiFactory.dinero(c.getValue().getValorConSigno())
        ));

        tabla.getColumns().addAll(colId, colFactura, colTipo, colProducto, colCantidad, colTotal);

        Venta[] hoy = ventas.historialDelDia();
        ObservableList<Venta> filas = FXCollections.observableArrayList();
        for (int i = 0; i < hoy.length; i++) {
            filas.add(hoy[i]);
        }
        tabla.setItems(filas);

        Label lblTotalDia = new Label("Total neto del día: " + UiFactory.dinero(ventas.gananciasDelDia()));
        lblTotalDia.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        box.getChildren().addAll(tabla, lblTotalDia);
        return box;
    }
}
