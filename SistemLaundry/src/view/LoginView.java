package view;

import controller.LoginController;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;
import model.User;

import java.io.File;

public class LoginView {

    private Stage stage;
    private LoginController loginController = new LoginController();

    public LoginView(Stage stage) {
        this.stage = stage;
    }

    public Scene createScene() {
        // ===== ROOT =====
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #0f172a;");

        // ===== LEFT PANEL - dekorasi =====
        StackPane leftPanel = createLeftPanel();
        root.setLeft(leftPanel);

        // ===== RIGHT PANEL - form login =====
        VBox rightPanel = createRightPanel();
        root.setCenter(rightPanel);

        Scene scene = new Scene(root, 900, 600);
        return scene;
    }

    private StackPane createLeftPanel() {
        StackPane panel = new StackPane();
        panel.setPrefWidth(400);
        panel.setStyle(
            "-fx-background-color: linear-gradient(to bottom right, #1e3a5f, #0f172a);"
        );

        VBox content = new VBox(20);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(50));

        // Logo area - load logo.png
        StackPane iconBox = new StackPane();
        iconBox.setPrefSize(110, 110);
        iconBox.setStyle(
            "-fx-background-color: rgba(59,130,246,0.15);" +
            "-fx-background-radius: 55px;"
        );

        File logoFile = new File("img/logo.png");
        if (logoFile.exists()) {
            try {
                Image logoImage = new Image(logoFile.toURI().toString());
                ImageView logoView = new ImageView(logoImage);
                logoView.setFitWidth(72);
                logoView.setFitHeight(72);
                logoView.setPreserveRatio(true);
                iconBox.getChildren().add(logoView);
            } catch (Exception ex) {
                Label fallback = new Label("SL");
                fallback.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #3b82f6;");
                iconBox.getChildren().add(fallback);
            }
        } else {
            Label fallback = new Label("SL");
            fallback.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #3b82f6;");
            iconBox.getChildren().add(fallback);
        }

        Text appName = new Text("Sistem Laundry");
        appName.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-fill: white;");

        Text appSub = new Text("Kelola laundry Anda dengan mudah\ndan profesional");
        appSub.setStyle("-fx-font-size: 13px; -fx-fill: #94a3b8; -fx-text-alignment: center;");
        appSub.setTextAlignment(TextAlignment.CENTER);

        // decorative shapes
        VBox featureList = new VBox(12);
        featureList.setPadding(new Insets(30, 0, 0, 0));
        String[] features = {"✓  Kelola data pelanggan", "✓  Manajemen layanan laundry", "✓  Laporan transaksi lengkap"};
        for (String f : features) {
            Label lbl = new Label(f);
            lbl.setStyle("-fx-text-fill: #cbd5e1; -fx-font-size: 13px;");
            featureList.getChildren().add(lbl);
        }

        content.getChildren().addAll(iconBox, appName, appSub, featureList);
        panel.getChildren().add(content);

        return panel;
    }

    private VBox createRightPanel() {
        VBox panel = new VBox(0);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(50, 60, 50, 60));
        panel.setStyle("-fx-background-color: #1e293b;");
        panel.setPrefWidth(500);

        // Card container
        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(40));
        card.setMaxWidth(380);
        card.setStyle(
            "-fx-background-color: #0f172a;" +
            "-fx-background-radius: 16px;" +
            "-fx-border-color: #334155;" +
            "-fx-border-width: 1px;" +
            "-fx-border-radius: 16px;"
        );

        // Drop shadow
        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.web("#000000", 0.4));
        shadow.setRadius(20);
        shadow.setOffsetY(8);
        card.setEffect(shadow);

        // Header
        Label title = new Label("Selamat Datang");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label subtitle = new Label("Masuk ke akun Anda");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #94a3b8;");

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #334155;");

        // Username field
        VBox usernameBox = new VBox(6);
        Label usernameLabel = new Label("Username");
        usernameLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #cbd5e1; -fx-font-weight: bold;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Masukkan username");
        usernameField.setStyle(
            "-fx-background-color: #1e293b;" +
            "-fx-text-fill: white;" +
            "-fx-prompt-text-fill: #475569;" +
            "-fx-border-color: #334155;" +
            "-fx-border-width: 1px;" +
            "-fx-border-radius: 8px;" +
            "-fx-background-radius: 8px;" +
            "-fx-padding: 10 14 10 14;" +
            "-fx-font-size: 14px;"
        );
        usernameField.setPrefHeight(44);
        usernameField.setMaxWidth(Double.MAX_VALUE);

        usernameBox.getChildren().addAll(usernameLabel, usernameField);

        // Password field
        VBox passwordBox = new VBox(6);
        Label passwordLabel = new Label("Password");
        passwordLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #cbd5e1; -fx-font-weight: bold;");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Masukkan password");
        passwordField.setStyle(
            "-fx-background-color: #1e293b;" +
            "-fx-text-fill: white;" +
            "-fx-prompt-text-fill: #475569;" +
            "-fx-border-color: #334155;" +
            "-fx-border-width: 1px;" +
            "-fx-border-radius: 8px;" +
            "-fx-background-radius: 8px;" +
            "-fx-padding: 10 14 10 14;" +
            "-fx-font-size: 14px;"
        );
        passwordField.setPrefHeight(44);
        passwordField.setMaxWidth(Double.MAX_VALUE);

        passwordBox.getChildren().addAll(passwordLabel, passwordField);

        // Error label
        Label errorLabel = new Label("");
        errorLabel.setStyle("-fx-text-fill: #ef4444; -fx-font-size: 12px;");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        // Login button
        Button loginBtn = new Button("Masuk");
        loginBtn.setMaxWidth(Double.MAX_VALUE);
        loginBtn.setPrefHeight(44);
        loginBtn.setStyle(
            "-fx-background-color: #3b82f6;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8px;" +
            "-fx-cursor: hand;"
        );

        loginBtn.setOnMouseEntered(e -> loginBtn.setStyle(
            "-fx-background-color: #2563eb;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8px;" +
            "-fx-cursor: hand;"
        ));
        loginBtn.setOnMouseExited(e -> loginBtn.setStyle(
            "-fx-background-color: #3b82f6;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8px;" +
            "-fx-cursor: hand;"
        ));

        // Register link
        HBox registerBox = new HBox(5);
        registerBox.setAlignment(Pos.CENTER);
        Label registerLabel = new Label("Belum punya akun?");
        registerLabel.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 13px;");

        Hyperlink registerLink = new Hyperlink("Daftar di sini");
        registerLink.setStyle("-fx-text-fill: #3b82f6; -fx-font-size: 13px; -fx-border-color: transparent;");

        registerBox.getChildren().addAll(registerLabel, registerLink);

        // Login action
        loginBtn.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String password = passwordField.getText();

            if (username.isEmpty() || password.isEmpty()) {
                showError(errorLabel, "Username dan password tidak boleh kosong!");
                return;
            }

            User user = loginController.login(username, password);
            if (user != null) {
                // Buka halaman utama
                MainView mainView = new MainView(stage, user);
                stage.setScene(mainView.createScene());
                stage.setTitle("Sistem Laundry - Dashboard");
                stage.setMaximized(true);
            } else {
                showError(errorLabel, "Username atau password salah!");
                passwordField.clear();
            }
        });

        // Register action
        registerLink.setOnAction(e -> {
            RegisterView registerView = new RegisterView(stage);
            stage.setScene(registerView.createScene());
        });

        // Enter key support
        passwordField.setOnAction(e -> loginBtn.fire());
        usernameField.setOnAction(e -> passwordField.requestFocus());

        card.getChildren().addAll(title, subtitle, sep, usernameBox, passwordBox, errorLabel, loginBtn, registerBox);

        // Center card
        VBox wrapper = new VBox();
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setStyle("-fx-background-color: #1e293b;");
        VBox.setVgrow(wrapper, Priority.ALWAYS);
        wrapper.getChildren().add(card);

        panel.getChildren().add(card);
        VBox.setVgrow(card, Priority.NEVER);
        panel.setAlignment(Pos.CENTER);

        return panel;
    }

    private void showError(Label errorLabel, String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
