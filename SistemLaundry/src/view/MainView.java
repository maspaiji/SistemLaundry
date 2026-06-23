package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import model.User;

import java.io.File;

public class MainView {

    private Stage stage;
    private User loggedUser;
    private BorderPane root;
    private StackPane contentArea;
    private Button activeBtn = null;

    public MainView(Stage stage, User loggedUser) {
        this.stage = stage;
        this.loggedUser = loggedUser;
    }

    public Scene createScene() {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #f1f5f9;");

        VBox sidebar = createSidebar();
        root.setLeft(sidebar);

        HBox header = createHeader();
        root.setTop(header);

        contentArea = new StackPane();
        contentArea.setStyle("-fx-background-color: #f1f5f9;");
        root.setCenter(contentArea);

        showPelanggan();

        return new Scene(root, 1100, 680);
    }

    // ===================== SIDEBAR =====================
    private VBox createSidebar() {
        VBox sidebar = new VBox(0);
        sidebar.setPrefWidth(230);
        sidebar.setStyle(
            "-fx-background-color: #0f172a;" +
            "-fx-border-color: #1e293b;" +
            "-fx-border-width: 0 1 0 0;"
        );

        // === LOGO AREA ===
        VBox logoArea = new VBox(5);
        logoArea.setPadding(new Insets(22, 20, 18, 20));
        logoArea.setStyle("-fx-border-color: #1e293b; -fx-border-width: 0 0 1 0;");

        HBox logoRow = new HBox(10);
        logoRow.setAlignment(Pos.CENTER_LEFT);

        // Load logo.png dari folder img/
        File logoFile = new File("img/logo.png");
        if (logoFile.exists()) {
            try {
                Image logoImage = new Image(logoFile.toURI().toString());
                ImageView logoView = new ImageView(logoImage);
                logoView.setFitWidth(36);
                logoView.setFitHeight(36);
                logoView.setPreserveRatio(true);
                logoRow.getChildren().add(logoView);
            } catch (Exception ex) {
                logoRow.getChildren().add(makeLogoFallback());
            }
        } else {
            logoRow.getChildren().add(makeLogoFallback());
        }

        VBox logoTextBox = new VBox(1);
        Label logoTitle = new Label("Sistem Laundry");
        logoTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label logoSub = new Label("Management System");
        logoSub.setStyle("-fx-font-size: 10px; -fx-text-fill: #64748b;");
        logoTextBox.getChildren().addAll(logoTitle, logoSub);
        logoRow.getChildren().add(logoTextBox);
        logoArea.getChildren().add(logoRow);

        // === LABEL NAVIGASI ===
        Label navLabel = new Label("MENU UTAMA");
        navLabel.setStyle(
            "-fx-font-size: 10px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #475569;" +
            "-fx-padding: 20 20 8 20;"
        );

        // === MENU ITEMS (emoji + teks, seperti semula) ===
        // 👥 dan 📊 dikembalikan seperti semula (bagus)
        // 💧 = Layanan (menggantikan 🫧 yang tidak render)
        // 💳 = Transaksi (menggantikan 🧾 yang tidak render)
        Button pelangganBtn = createSidebarButton("👥", "Pelanggan");
        Button layananBtn   = createSidebarButton("💧", "Layanan");
        Button transaksiBtn = createSidebarButton("💳", "Transaksi");
        Button laporanBtn   = createSidebarButton("📊", "Laporan");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        // === BOTTOM: user info + logout ===
        VBox bottomArea = new VBox(0);
        bottomArea.setStyle("-fx-border-color: #1e293b; -fx-border-width: 1 0 0 0;");
        bottomArea.setPadding(new Insets(12, 0, 12, 0));

        HBox userInfo = new HBox(10);
        userInfo.setPadding(new Insets(8, 20, 8, 20));
        userInfo.setAlignment(Pos.CENTER_LEFT);

        StackPane avatar = new StackPane();
        avatar.setPrefSize(36, 36);
        avatar.setStyle("-fx-background-color: #3b82f6; -fx-background-radius: 50%;");
        String initial = (loggedUser.getNama() != null && !loggedUser.getNama().isEmpty())
                ? String.valueOf(loggedUser.getNama().charAt(0)).toUpperCase() : "U";
        Label avatarLabel = new Label(initial);
        avatarLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");
        avatar.getChildren().add(avatarLabel);

        VBox userText = new VBox(2);
        Label userName = new Label(loggedUser.getNama() != null ? loggedUser.getNama() : loggedUser.getUsername());
        userName.setStyle("-fx-text-fill: white; -fx-font-size: 13px; -fx-font-weight: bold;");
        Label userRole = new Label("@" + loggedUser.getUsername());
        userRole.setStyle("-fx-text-fill: #64748b; -fx-font-size: 11px;");
        userText.getChildren().addAll(userName, userRole);
        userInfo.getChildren().addAll(avatar, userText);

        Button logoutBtn = createSidebarButton("🚪", "Keluar");
        logoutBtn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #ef4444;" +
            "-fx-font-size: 13px;" +
            "-fx-alignment: center-left;" +
            "-fx-padding: 10 20 10 20;" +
            "-fx-cursor: hand;" +
            "-fx-border-color: transparent;"
        );
        logoutBtn.setMaxWidth(Double.MAX_VALUE);

        bottomArea.getChildren().addAll(userInfo, logoutBtn);

        // === CLICK ACTIONS ===
        pelangganBtn.setOnAction(e -> {
            setActiveBtn(pelangganBtn);
            showPelanggan();
        });
        layananBtn.setOnAction(e -> {
            setActiveBtn(layananBtn);
            showPlaceholder("💧", "Layanan", "Modul Layanan belum tersedia");
        });
        transaksiBtn.setOnAction(e -> {
            setActiveBtn(transaksiBtn);
            showPlaceholder("💳", "Transaksi", "Modul Transaksi belum tersedia");
        });
        laporanBtn.setOnAction(e -> {
            setActiveBtn(laporanBtn);
            showPlaceholder("📊", "Laporan", "Modul Laporan belum tersedia");
        });
        logoutBtn.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Konfirmasi Keluar");
            alert.setHeaderText(null);
            alert.setContentText("Apakah Anda yakin ingin keluar?");
            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    LoginView loginView = new LoginView(stage);
                    stage.setScene(loginView.createScene());
                    stage.setMaximized(false);
                    stage.setWidth(900);
                    stage.setHeight(570);
                    stage.centerOnScreen();
                    stage.setTitle("Sistem Laundry - Login");
                }
            });
        });

        setActiveBtn(pelangganBtn);

        sidebar.getChildren().addAll(
            logoArea, navLabel,
            pelangganBtn, layananBtn, transaksiBtn, laporanBtn,
            spacer, bottomArea
        );

        return sidebar;
    }

    private StackPane makeLogoFallback() {
        StackPane iconBox = new StackPane();
        iconBox.setPrefSize(36, 36);
        iconBox.setStyle("-fx-background-color: #3b82f6; -fx-background-radius: 8px;");
        Label lbl = new Label("SL");
        lbl.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 14px;");
        iconBox.getChildren().add(lbl);
        return iconBox;
    }

    private Button createSidebarButton(String icon, String text) {
        Button btn = new Button(icon + "  " + text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #94a3b8;" +
            "-fx-font-size: 13px;" +
            "-fx-alignment: center-left;" +
            "-fx-padding: 10 20 10 20;" +
            "-fx-cursor: hand;" +
            "-fx-border-color: transparent;" +
            "-fx-background-radius: 0;"
        );
        btn.setOnMouseEntered(e -> {
            if (btn != activeBtn) {
                btn.setStyle(
                    "-fx-background-color: #1e293b;" +
                    "-fx-text-fill: white;" +
                    "-fx-font-size: 13px;" +
                    "-fx-alignment: center-left;" +
                    "-fx-padding: 10 20 10 20;" +
                    "-fx-cursor: hand;" +
                    "-fx-background-radius: 0;"
                );
            }
        });
        btn.setOnMouseExited(e -> {
            if (btn != activeBtn) {
                btn.setStyle(
                    "-fx-background-color: transparent;" +
                    "-fx-text-fill: #94a3b8;" +
                    "-fx-font-size: 13px;" +
                    "-fx-alignment: center-left;" +
                    "-fx-padding: 10 20 10 20;" +
                    "-fx-cursor: hand;" +
                    "-fx-background-radius: 0;"
                );
            }
        });
        return btn;
    }

    private void setActiveBtn(Button btn) {
        if (activeBtn != null) {
            activeBtn.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: #94a3b8;" +
                "-fx-font-size: 13px;" +
                "-fx-alignment: center-left;" +
                "-fx-padding: 10 20 10 20;" +
                "-fx-cursor: hand;" +
                "-fx-background-radius: 0;"
            );
        }
        activeBtn = btn;
        btn.setStyle(
            "-fx-background-color: #1e3a5f;" +
            "-fx-text-fill: #60a5fa;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-alignment: center-left;" +
            "-fx-padding: 10 20 10 20;" +
            "-fx-cursor: hand;" +
            "-fx-border-color: #3b82f6;" +
            "-fx-border-width: 0 0 0 3;" +
            "-fx-background-radius: 0;"
        );
    }

    // ===================== HEADER =====================
    private HBox createHeader() {
        HBox header = new HBox();
        header.setPadding(new Insets(14, 24, 14, 24));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #e2e8f0;" +
            "-fx-border-width: 0 0 1 0;"
        );

        // Logo kecil di header
        HBox titleBox = new HBox(10);
        titleBox.setAlignment(Pos.CENTER_LEFT);
        File logoFile = new File("img/logo.png");
        if (logoFile.exists()) {
            try {
                Image logoImage = new Image(logoFile.toURI().toString());
                ImageView logoView = new ImageView(logoImage);
                logoView.setFitWidth(26);
                logoView.setFitHeight(26);
                logoView.setPreserveRatio(true);
                titleBox.getChildren().add(logoView);
            } catch (Exception ignored) {}
        }
        Label appTitle = new Label("Sistem Laundry");
        appTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        titleBox.getChildren().add(appTitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label welcomeLabel = new Label("Halo, " + (loggedUser.getNama() != null ? loggedUser.getNama() : loggedUser.getUsername()) + " 👋");
        welcomeLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569;");

        header.getChildren().addAll(titleBox, spacer, welcomeLabel);
        return header;
    }

    // ===================== CONTENT =====================
    private void showPelanggan() {
        contentArea.getChildren().clear();
        PelangganView pelangganView = new PelangganView();
        contentArea.getChildren().add(pelangganView.createView());
    }

    private void showPlaceholder(String icon, String title, String msg) {
        contentArea.getChildren().clear();
        VBox placeholder = new VBox(16);
        placeholder.setAlignment(Pos.CENTER);

        Label iconLbl = new Label(icon);
        iconLbl.setStyle("-fx-font-size: 52px;");

        Label titleLbl = new Label(title);
        titleLbl.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

        Label msgLbl = new Label(msg);
        msgLbl.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748b;");

        placeholder.getChildren().addAll(iconLbl, titleLbl, msgLbl);
        contentArea.getChildren().add(placeholder);
    }
}
