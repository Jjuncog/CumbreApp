package view;

import controller.Inventario;
import controller.Prestamos;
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
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import models.Prestamo;
import models.Producto;

public class VistaPrestamos {

    private final Prestamos prestamos;
    private final Inventario inventario;

    private int idFacturaActual;
    private VBox zonaSubvista;
    private Button tabAnadir;
    private Button tabDevolver;
    private Button tabConsultar;
    private Button tabPendientes;

    public VistaPrestamos(Prestamos prestamos, Inventario inventario) {
        this.prestamos = prestamos;
        this.inventario = inventario;
        this.idFacturaActual = prestamos.generarNuevoIdFactura();
    }

    public Node getView() {
        VBox root = new VBox(16);
        root.setPadding(new Insets(4));

        Label titulo = new Label("Gestión de Préstamos de Equipos");
        titulo.getStyleClass().add("section-title");

        tabAnadir    = new Button("1. Añadir Préstamo");
        tabDevolver  = new Button("2. Registrar Devolución");
        tabConsultar = new Button("3. Consultar Préstamo");
        tabPendientes = new Button("4. Préstamos Pendientes");

        Button[] tabs = {tabAnadir, tabDevolver, tabConsultar, tabPendientes};
        for (Button b : tabs) {
            b.getStyleClass().add("tab-btn");
        }

        tabAnadir.setOnAction(e -> cambiarPestana(tabAnadir, vistaAnadirPrestamo()));
        tabDevolver.setOnAction(e -> cambiarPestana(tabDevolver, vistaDevolverPrestamo()));
        tabConsultar.setOnAction(e -> cambiarPestana(tabConsultar, vistaConsultarPrestamo()));
        tabPendientes.setOnAction(e -> cambiarPestana(tabPendientes, vistaPendientes()));

        HBox barraPestanas = new HBox(10, tabAnadir, tabDevolver, tabConsultar, tabPendientes);
        barraPestanas.setAlignment(Pos.CENTER_LEFT);

        zonaSubvista = new VBox(16);
        VBox.setVgrow(zonaSubvista, Priority.ALWAYS);
        cambiarPestana(tabAnadir, vistaAnadirPrestamo());

        root.getChildren().addAll(titulo, barraPestanas, zonaSubvista);
        return root;
    }

    private void cambiarPestana(Button activa, Node vista) {
        Button[] tabs = {tabAnadir, tabDevolver, tabConsultar, tabPendientes};
        for (Button b : tabs) {
            b.getStyleClass().remove("tab-btn-active");
        }
        activa.getStyleClass().add("tab-btn-active");
        zonaSubvista.getChildren().setAll(vista);
    }

    private Node vistaAnadirPrestamo() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card-pane");
        card.setPadding(new Insets(20));

        Label lblFactura = new Label("Factura de préstamo en curso: N° " + idFacturaActual);
        lblFactura.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField txtIdCliente = new TextField();
        txtIdCliente.setPromptText("ID del cliente");
        txtIdCliente.setMaxWidth(340);

        TextField txtNombre = new TextField();
        txtNombre.setPromptText("Nombre del cliente");
        txtNombre.setMaxWidth(340);

        TextField txtContacto = new TextField();
        txtContacto.setPromptText("Contacto (correo) del cliente");
        txtContacto.setMaxWidth(340);

        TextField txtDias = new TextField();
        txtDias.setPromptText("Días de préstamo");
        txtDias.setMaxWidth(340);

        ComboBox<Producto> comboProductos = new ComboBox<>();
        comboProductos.setPrefWidth(460);
        comboProductos.setPromptText("Seleccione un producto");
        cargarProductos(comboProductos);

        TextField txtCantidad = new TextField();
        txtCantidad.setPromptText("Cantidad");
        txtCantidad.setMaxWidth(340);

        Button btnCrear = new Button("Registrar Préstamo");
        btnCrear.getStyleClass().add("danger-btn");

        Button btnNuevaFactura = new Button("Finalizar Factura y Generar Siguiente");
        btnNuevaFactura.getStyleClass().add("icon-btn");

        HBox filaBotones = new HBox(12, btnCrear, btnNuevaFactura);
        filaBotones.setAlignment(Pos.CENTER_LEFT);

        btnCrear.setOnAction(e -> {
            Producto prod = comboProductos.getValue();
            if (prod == null) {
                UiFactory.mostrarError("Producto requerido", "Seleccione un producto.");
                return;
            }
            try {
                int idCliente = Integer.parseInt(txtIdCliente.getText().trim());
                String nombre = txtNombre.getText().trim();
                String contacto = txtContacto.getText().trim();
                int dias = Integer.parseInt(txtDias.getText().trim());
                int cantidad = Integer.parseInt(txtCantidad.getText().trim());

                Prestamo nuevo = prestamos.crearPrestamo(
                        idFacturaActual, idCliente, nombre, contacto, dias, prod.getId(), cantidad
                );

                txtDias.clear();
                txtCantidad.clear();
                cargarProductos(comboProductos);
                UiFactory.mostrarInfo("Préstamo registrado", textoFicha(nuevo));
            } catch (NumberFormatException ex) {
                UiFactory.mostrarError("Datos inválidos", "ID cliente, días y cantidad deben ser números enteros.");
            } catch (RuntimeException ex) {
                UiFactory.mostrarError("Error al crear préstamo", ex.getMessage());
            }
        });

        btnNuevaFactura.setOnAction(e -> {
            idFacturaActual = prestamos.generarNuevoIdFactura();
            lblFactura.setText("Factura de préstamo en curso: N° " + idFacturaActual);
        });

        card.getChildren().addAll(
                lblFactura, txtIdCliente, txtNombre, txtContacto,
                txtDias, comboProductos, txtCantidad, filaBotones
        );
        return card;
    }

    private Node vistaDevolverPrestamo() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card-pane");
        card.setPadding(new Insets(20));

        Label lblTitulo = new Label("Registrar Devolución de Equipo");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField txtIdPrestamo = new TextField();
        txtIdPrestamo.setPromptText("ID del préstamo a devolver");
        txtIdPrestamo.setMaxWidth(260);

        Button btnDevolver = new Button("Registrar Devolución");
        btnDevolver.getStyleClass().add("danger-btn");

        btnDevolver.setOnAction(e -> {
            try {
                int id = Integer.parseInt(txtIdPrestamo.getText().trim());
                Prestamo p = prestamos.registrarDevolucion(id);
                txtIdPrestamo.clear();
                UiFactory.mostrarInfo(
                        "Devolución registrada",
                        "Se regresaron " + p.getCantidad() + " unidades de "
                                + inventario.nombreProducto(p.getIdProducto()) + " al inventario."
                );
            } catch (NumberFormatException ex) {
                UiFactory.mostrarError("ID inválido", "Ingrese un número entero válido.");
            } catch (RuntimeException ex) {
                UiFactory.mostrarError("Error en devolución", ex.getMessage());
            }
        });

        card.getChildren().addAll(lblTitulo, txtIdPrestamo, btnDevolver);
        return card;
    }

    private Node vistaConsultarPrestamo() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card-pane");
        card.setPadding(new Insets(20));

        Label lblTitulo = new Label("Consultar Préstamo y Factura");
        lblTitulo.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TextField txtId = new TextField();
        txtId.setPromptText("ID del préstamo");
        txtId.setMaxWidth(260);

        Button btnConsultar = new Button("Consultar");
        btnConsultar.getStyleClass().add("danger-btn");

        btnConsultar.setOnAction(e -> {
            try {
                int id = Integer.parseInt(txtId.getText().trim());
                Prestamo p = prestamos.buscarPrestamo(id);
                if (p == null) {
                    UiFactory.mostrarError("No encontrado", "No existe el préstamo " + id + ".");
                    return;
                }
                UiFactory.mostrarInfo("Detalle Préstamo #" + p.getIdPrestamo(), textoFacturaPrestamo(p.getIdFactura()));
            } catch (NumberFormatException ex) {
                UiFactory.mostrarError("ID inválido", "Ingrese un número entero válido.");
            }
        });

        card.getChildren().addAll(lblTitulo, txtId, btnConsultar);
        return card;
    }

    private Node vistaPendientes() {
        VBox box = new VBox(14);
        VBox.setVgrow(box, Priority.ALWAYS);

        TableView<Prestamo> tabla = new TableView<>();
        tabla.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tabla, Priority.ALWAYS);

        TableColumn<Prestamo, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getIdPrestamo()).asObject());

        TableColumn<Prestamo, String> colCliente = new TableColumn<>("Cliente");
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCliente()));

        TableColumn<Prestamo, String> colProducto = new TableColumn<>("Producto");
        colProducto.setCellValueFactory(c -> new SimpleStringProperty(
                inventario.nombreProducto(c.getValue().getIdProducto())
        ));

        TableColumn<Prestamo, Integer> colCantidad = new TableColumn<>("Cantidad");
        colCantidad.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidad()).asObject());

        TableColumn<Prestamo, String> colDevolucion = new TableColumn<>("Fecha Devolución");
        colDevolucion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaDevolucion().toString()));

        TableColumn<Prestamo, String> colEstado = new TableColumn<>("Estado");
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));

        tabla.getColumns().addAll(colId, colCliente, colProducto, colCantidad, colDevolucion, colEstado);

        Prestamo[] pendientes = prestamos.prestamosPendientes();
        ObservableList<Prestamo> lista = FXCollections.observableArrayList();
        for (int i = 0; i < pendientes.length; i++) {
            lista.add(pendientes[i]);
        }
        tabla.setItems(lista);

        box.getChildren().add(tabla);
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

    private String textoFicha(Prestamo p) {
        long dias = p.getFechaDevolucion().toEpochDay() - p.getFechaPrestamo().toEpochDay();
        return "PRÉSTAMO #" + p.getIdPrestamo() + " (Factura N° " + p.getIdFactura() + ")\n"
                + "Cliente: " + p.getNombreCliente() + " (ID: " + p.getIdCliente() + ")\n"
                + "Contacto: " + p.getContactoCliente() + "\n"
                + "Fecha préstamo: " + p.getFechaPrestamo() + "\n"
                + "Devolución: " + p.getFechaDevolucion() + " (después de " + dias + " días)\n"
                + "Producto: " + inventario.nombreProducto(p.getIdProducto()) + " (x" + p.getCantidad() + ")\n"
                + "Estado: " + p.getEstado() + "\n"
                + "Valor: " + UiFactory.dinero(p.getValor());
    }

    private String textoFacturaPrestamo(int idFactura) {
        Prestamo[] detalle = prestamos.obtenerPrestamosPorFactura(idFactura);
        if (detalle.length == 0) {
            return "No se encontraron préstamos para la factura N° " + idFactura;
        }
        Prestamo base = detalle[0];
        StringBuilder sb = new StringBuilder();
        sb.append("FACTURA DE PRÉSTAMO N° ").append(idFactura).append("\n");
        sb.append("Cliente: ").append(base.getNombreCliente()).append(" (ID: ").append(base.getIdCliente()).append(")\n");
        sb.append("Contacto: ").append(base.getContactoCliente()).append("\n");
        sb.append("Fecha: ").append(base.getFechaPrestamo()).append("\n");
        sb.append("--------------------------------------------------\n");

        double total = 0;
        for (int i = 0; i < detalle.length; i++) {
            Prestamo p = detalle[i];
            long dias = p.getFechaDevolucion().toEpochDay() - p.getFechaPrestamo().toEpochDay();
            sb.append(p.getCantidad()).append("x ").append(inventario.nombreProducto(p.getIdProducto()))
              .append(" | ").append(dias).append(" días | Vence: ").append(p.getFechaDevolucion())
              .append(" -> ").append(UiFactory.dinero(p.getValor())).append("\n");
            total += p.getValor();
        }
        sb.append("--------------------------------------------------\n");
        sb.append("GRAN TOTAL A PAGAR: ").append(UiFactory.dinero(total));
        return sb.toString();
    }
}
