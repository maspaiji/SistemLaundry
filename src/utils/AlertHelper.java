package utils;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class AlertHelper {

        public static void showAlert(
                        String title,
                        String message) {

                Stage stage = new Stage();

                stage.initModality(Modality.APPLICATION_MODAL);

                // TITLE

                Label lblTitle = new Label(title);

                lblTitle.setStyle(
                                "-fx-font-size: 20px;" +
                                                "-fx-font-weight: bold;" +
                                                "-fx-text-fill: white;");

                // MESSAGE

                Label lblMessage = new Label(message);

                lblMessage.setStyle(
                                "-fx-font-size: 14px;" +
                                                "-fx-text-fill: #cbd5e1;");

                // BUTTON

                Button btnOk = new Button("OK");

                btnOk.setPrefWidth(120);

                btnOk.setStyle(
                                "-fx-background-color: #ef4444;" +
                                                "-fx-text-fill: white;" +
                                                "-fx-font-size: 14px;" +
                                                "-fx-font-weight: bold;" +
                                                "-fx-background-radius: 10px;" +
                                                "-fx-cursor: hand;");

                btnOk.setOnAction(e -> stage.close());

                // LAYOUT

                VBox root = new VBox(20);

                root.setAlignment(Pos.CENTER);

                root.setPadding(new Insets(30));

                root.setStyle(
                                "-fx-background-color: #0f172a;" +
                                                "-fx-background-radius: 20px;");

                root.getChildren().addAll(
                                lblTitle,
                                lblMessage,
                                btnOk);

                // SCENE

                Scene scene = new Scene(root, 350, 220);

                stage.setScene(scene);

                stage.setResizable(false);

                stage.showAndWait();
        }
}