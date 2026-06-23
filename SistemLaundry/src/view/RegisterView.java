package view;

import controller.RegisterController;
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

import java.io.File;

public class RegisterView {

    private Stage stage;
    private RegisterController registerController = new RegisterController();

    // Form fields sebagai instance variable
    private TextField namaField;
    private TextField usernameField;
    private TextField emailField;
    private PasswordField passwordField;
    private PasswordField konfirmField;

    public RegisterView(Stage stage) {
        this.stage = stage;
    }

    public Scene createScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #0f172a;");

        // Left panel
        StackPane leftPanel = createLeftPanel();
        root.setLeft(leftPanel);

        // Right panel - dibungkus ScrollPane agar tidak tertutup taskbar
        VBox rightPanel = createRightPanel();

        ScrollPane scrollPane = new ScrollPane(rightPanel);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setStyle(
            "-fx-background-color: #1e293b;" +
            "-fx-background: #1e293b;" +
            "-fx-border-color: transparent;"
        );
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        root.setCenter(scrollPane);

        // Ukuran window lebih kecil supaya tidak tertutup taskbar Windows
        return new Scene(root, 900, 570);
    }

    private StackPane createLeftPanel() {
        StackPane panel = new StackPane();
        panel.setPrefWidth(380);
        panel.setStyle("-fx-background-color: linear-gradient(to bottom right, #064e3b, #0f172a);");

        VBox content = new VBox(18);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(50));

        Label icon;
        File logoFile = new File("img/logo.png");
        if (logoFile.exists()) {
            try {
                Image logoImage = new Image(logoFile.toURI().toString());
                ImageView logoView = new ImageView(logoImage);
                logoView.setFitWidth(68);
                logoView.setFitHeight(68);
                logoView.setPreserveRatio(true);
                content.getChildren().add(logoView);
            } catch (Exception ex) {
                icon = new Label("SL");
                icon.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #6ee7b7;");
                content.getChildren().add(icon);
            }
        } else {
            icon = new Label("SL");
            icon.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #6ee7b7;");
            content.getChildren().add(icon);
        }

        Text appName = new Text("Bergabung Sekarang");
        appName.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-fill: white;");

        Text appSub = new Text("Buat akun baru untuk mulai mengelola\nsistem laundry Anda");
        appSub.setStyle("-fx-font-size: 13px; -fx-fill: #94a3b8; -fx-text-alignment: center;");
        appSub.setTextAlignment(TextAlignment.CENTER);

        VBox steps = new VBox(12);
        steps.setPadding(new Insets(25, 0, 0, 0));
        String[] stepText = {"① Isi data diri Anda", "② Buat username & password", "③ Langsung bisa masuk!"};
        for (String s : stepText) {
            Label lbl = new Label(s);
            lbl.setStyle("-fx-text-fill: #6ee7b7; -fx-font-size: 13px;");
            steps.getChildren().add(lbl);
        }

        content.getChildren().addAll(appName, appSub, steps);
        panel.getChildren().add(content);
        return panel;
    }

    private VBox createRightPanel() {
        VBox panel = new VBox(0);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(20, 50, 20, 50)); // padding dikurangi
        panel.setStyle("-fx-background-color: #1e293b;");
        panel.setMinHeight(Region.USE_PREF_SIZE);

        VBox card = new VBox(12); // spacing dikurangi dari 16 -> 12
        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(25)); // padding dikurangi dari 35 -> 25
        card.setMaxWidth(400);
        card.setStyle(
            "-fx-background-color: #0f172a;" +
            "-fx-background-radius: 16px;" +
            "-fx-border-color: #334155;" +
            "-fx-border-width: 1px;" +
            "-fx-border-radius: 16px;"
        );

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.web("#000000", 0.4));
        shadow.setRadius(20);
        shadow.setOffsetY(8);
        card.setEffect(shadow);

        Label title = new Label("Buat Akun Baru");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label subtitle = new Label("Lengkapi semua data di bawah ini");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #94a3b8;");

        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: #334155;");

        // Nama Lengkap
        VBox namaBox = new VBox(6);
        Label namaLbl = new Label("Nama Lengkap");
        namaLbl.setStyle("-fx-font-size: 13px; -fx-text-fill: #cbd5e1; -fx-font-weight: bold;");
        namaField = new TextField();
        namaField.setPromptText("Masukkan nama lengkap");
        styleField(namaField);
        namaBox.getChildren().addAll(namaLbl, namaField);

        // Username
        VBox usernameBox = new VBox(6);
        Label usernameLbl = new Label("Username");
        usernameLbl.setStyle("-fx-font-size: 13px; -fx-text-fill: #cbd5e1; -fx-font-weight: bold;");
        usernameField = new TextField();
        usernameField.setPromptText("Masukkan username");
        styleField(usernameField);
        usernameBox.getChildren().addAll(usernameLbl, usernameField);

        // Email
        VBox emailBox = new VBox(6);
        Label emailLbl = new Label("Email");
        emailLbl.setStyle("-fx-font-size: 13px; -fx-text-fill: #cbd5e1; -fx-font-weight: bold;");
        emailField = new TextField();
        emailField.setPromptText("Masukkan email");
        styleField(emailField);
        emailBox.getChildren().addAll(emailLbl, emailField);

        // Password
        VBox passBox = new VBox(6);
        Label passLabel = new Label("Password");
        passLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #cbd5e1; -fx-font-weight: bold;");
        passwordField = new PasswordField();
        passwordField.setPromptText("Masukkan password");
        styleField(passwordField);
        passBox.getChildren().addAll(passLabel, passwordField);

        // Konfirmasi Password
        VBox konfPass = new VBox(6);
        Label konfLabel = new Label("Konfirmasi Password");
        konfLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #cbd5e1; -fx-font-weight: bold;");
        konfirmField = new PasswordField();
        konfirmField.setPromptText("Ulangi password");
        styleField(konfirmField);
        konfPass.getChildren().addAll(konfLabel, konfirmField);

        // Pesan
        Label msgLabel = new Label("");
        msgLabel.setStyle("-fx-font-size: 12px;");
        msgLabel.setVisible(false);
        msgLabel.setManaged(false);
        msgLabel.setWrapText(true);

        // Daftar Button
        Button registerBtn = new Button("Daftar Sekarang");
        registerBtn.setMaxWidth(Double.MAX_VALUE);
        registerBtn.setPrefHeight(40); // tinggi dikurangi sedikit
        registerBtn.setStyle(
            "-fx-background-color: #10b981;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8px;" +
            "-fx-cursor: hand;"
        );
        registerBtn.setOnMouseEntered(e -> registerBtn.setStyle(
            "-fx-background-color: #059669;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8px;" +
            "-fx-cursor: hand;"
        ));
        registerBtn.setOnMouseExited(e -> registerBtn.setStyle(
            "-fx-background-color: #10b981;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8px;" +
            "-fx-cursor: hand;"
        ));

        // Login link
        HBox loginBox = new HBox(5);
        loginBox.setAlignment(Pos.CENTER);
        Label loginLabel = new Label("Sudah punya akun?");
        loginLabel.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 13px;");
        Hyperlink loginLink = new Hyperlink("Masuk di sini");
        loginLink.setStyle("-fx-text-fill: #3b82f6; -fx-font-size: 13px; -fx-border-color: transparent;");
        loginBox.getChildren().addAll(loginLabel, loginLink);

        // Register action
        registerBtn.setOnAction(e -> {
            String nama = namaField.getText().trim();
            String username = usernameField.getText().trim();
            String email = emailField.getText().trim();
            String password = passwordField.getText();
            String konfirm = konfirmField.getText();

            if (nama.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty()) {
                showMsg(msgLabel, "Semua field harus diisi!", false);
                return;
            }
            if (!password.equals(konfirm)) {
                showMsg(msgLabel, "Password dan konfirmasi tidak cocok!", false);
                return;
            }
            if (password.length() < 6) {
                showMsg(msgLabel, "Password minimal 6 karakter!", false);
                return;
            }
            if (registerController.isUsernameExists(username)) {
                showMsg(msgLabel, "Username sudah digunakan!", false);
                return;
            }
            if (registerController.isEmailExists(email)) {
                showMsg(msgLabel, "Email sudah terdaftar!", false);
                return;
            }

            boolean success = registerController.register(username, password, email, nama);
            if (success) {
                showMsg(msgLabel, "✓ Registrasi berhasil! Silakan login.", true);
                namaField.clear();
                usernameField.clear();
                emailField.clear();
                passwordField.clear();
                konfirmField.clear();
            } else {
                showMsg(msgLabel, "Registrasi gagal. Coba lagi.", false);
            }
        });

        loginLink.setOnAction(e -> {
            LoginView loginView = new LoginView(stage);
            stage.setScene(loginView.createScene());
        });

        card.getChildren().addAll(title, subtitle, sep, namaBox, usernameBox, emailBox, passBox, konfPass, msgLabel, registerBtn, loginBox);
        panel.getChildren().add(card);
        panel.setAlignment(Pos.CENTER);
        return panel;
    }

    private void styleField(Control field) {
        field.setStyle(
            "-fx-background-color: #1e293b;" +
            "-fx-text-fill: white;" +
            "-fx-prompt-text-fill: #475569;" +
            "-fx-border-color: #334155;" +
            "-fx-border-width: 1px;" +
            "-fx-border-radius: 8px;" +
            "-fx-background-radius: 8px;" +
            "-fx-padding: 7 14 7 14;" + // padding atas-bawah dikurangi
            "-fx-font-size: 13px;"
        );
        ((Region) field).setPrefHeight(38); // tinggi dikurangi dari 44 -> 38
        ((Region) field).setMaxWidth(Double.MAX_VALUE);
    }

    private void showMsg(Label label, String message, boolean success) {
        label.setText(message);
        label.setVisible(true);
        label.setManaged(true);
        if (success) {
            label.setStyle("-fx-text-fill: #10b981; -fx-font-size: 12px;");
        } else {
            label.setStyle("-fx-text-fill: #ef4444; -fx-font-size: 12px;");
        }
    }
}
