package view;

import controller.FinalizarDia;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;

import java.util.Optional;

public class VistaFinalizarDia {

    private final FinalizarDia finalizarDia;

    public VistaFinalizarDia(FinalizarDia finalizarDia) {
        this.finalizarDia = finalizarDia;
    }

    public Node getView() {
        VBox card = new VBox(12);
        card.getStyleClass().add("card-pane");
        card.setPadding(new Insets(24));

        Label titulo = new Label("Cierre del Día");
        titulo.getStyleClass().add("section-title");

        Label lblFecha = new Label("Fecha: " + finalizarDia.getFecha());
        Label lblGananciasVentas = new Label("Ganancias por ventas: " + UiFactory.dinero(finalizarDia.gananciasVentas()));
        Label lblMovVentas = new Label("Ventas y correcciones registradas: " + finalizarDia.movimientosVentas());
        Label lblGananciasPrestamos = new Label("Ganancias por préstamos: " + UiFactory.dinero(finalizarDia.gananciasPrestamos()));
        Label lblMovPrestamos = new Label("Préstamos registrados: " + finalizarDia.prestamosRegistrados());

        Separator sep = new Separator();

        Label lblTotalGanancias = new Label("Ganancias totales: " + UiFactory.dinero(finalizarDia.gananciasTotales()));
        lblTotalGanancias.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        Label lblTotalMovimientos = new Label("Movimientos totales: " + finalizarDia.movimientosTotales());
        lblTotalMovimientos.setStyle("-fx-font-size: 15px; -fx-font-weight: bold;");

        Button btnConfirmarCierre = new Button("Confirmar Cierre y Salir");
        btnConfirmarCierre.getStyleClass().add("danger-btn");

        btnConfirmarCierre.setOnAction(e -> {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Cerrar aplicación");
            confirm.setHeaderText("Cierre de jornada");
            confirm.setContentText("¿Desea cerrar el programa?");
            Optional<ButtonType> resp = confirm.showAndWait();

            if (resp.isPresent() && resp.get() == ButtonType.OK) {
                Platform.exit();
            }
        });

        card.getChildren().addAll(
                titulo, lblFecha,
                lblGananciasVentas, lblMovVentas,
                lblGananciasPrestamos, lblMovPrestamos,
                sep, lblTotalGanancias, lblTotalMovimientos,
                btnConfirmarCierre
        );
        return card;
    }
}
