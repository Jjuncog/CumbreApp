package view;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class VistaFinalizarDia {
    public Node getView() {
        VBox root = new VBox(16);
        root.getStyleClass().add("card-pane");
        root.setPadding(new Insets(24));

        Label title = new Label("Finalizar Día");
        title.getStyleClass().add("section-title");

        Label desc = new Label("Resumen diario, cierre de caja y exportación a Excel.");
        desc.getStyleClass().add("muted-label");

        root.getChildren().addAll(title, desc);
        return root;
    }
}