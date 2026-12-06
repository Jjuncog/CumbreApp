package view;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class VistaPrestamos {
    public Node getView() {
        VBox root = new VBox(16);
        root.getStyleClass().add("card-pane");
        root.setPadding(new Insets(24));

        Label title = new Label("Menú de Préstamos");
        title.getStyleClass().add("section-title");

        Label desc = new Label("Control de equipos prestados y devoluciones.");
        desc.getStyleClass().add("muted-label");

        root.getChildren().addAll(title, desc);
        return root;
    }
}