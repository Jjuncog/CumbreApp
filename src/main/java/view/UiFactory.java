package view;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

// Utilidades compartidas entre las vistas: formato de moneda, alertas y tarjetas base
public class UiFactory {

    public static String dinero(double valor) {
        if (valor < 0) {
            return String.format("-$%,.0f", -valor);
        }
        return String.format("$%,.0f", valor);
    }

    public static void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("CumbreApp - Error");
        alert.setHeaderText(titulo);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    public static void mostrarInfo(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("CumbreApp");
        alert.setHeaderText(titulo);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    // Genera una vista base mientras se implementan los controles de un módulo
    public static Node crearVistaEnConstruccion(String modulo, String descripcion) {
        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("card");

        Label titulo = new Label("Módulo: " + modulo);
        titulo.getStyleClass().add("section-title");

        Label desc = new Label(descripcion);
        desc.getStyleClass().add("subtitle");

        box.getChildren().addAll(titulo, desc);
        return box;
    }
}