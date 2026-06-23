package app;

import java.io.File;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class MainApp extends Application {

    private static Stage primaryWindow;
    private static Scene primaryScene;
    private static BorderPane mainLayout;

    @Override
    public void start(Stage primaryStage) throws Exception {
        primaryWindow = primaryStage;
        primaryWindow.setTitle("Sistem Informasi Laundry");
        primaryWindow.setResizable(true);

        primaryScene = new Scene(new StackPane(), 1280, 720);
        primaryWindow.setScene(primaryScene);
        primaryWindow.setMaximized(true);

        showFullScreen("src/modules/login/view/login.fxml");

        primaryWindow.show();
    }

    // --- FITUR BARU: Getter untuk mengakses mainLayout dari Controller lain ---
    public static BorderPane getMainLayout() {
        return mainLayout;
    }

    // Menampilkan halaman Login
    public static void showFullScreen(String fxmlPath) {
        try {
            Parent root = FXMLLoader.load(new File(fxmlPath).toURI().toURL());

            // Tambahkan CSS jika diperlukan
            String cssPath = new File("src/modules/login/css/login.css").toURI().toString();
            if (!primaryScene.getStylesheets().contains(cssPath)) {
                primaryScene.getStylesheets().add(cssPath);
            }

            primaryScene.setRoot(root);
        } catch (Exception e) {
            System.err.println("[MainApp] Gagal memuat Full Screen: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Menampilkan Dashboard
    public static void loadMainLayout() {
        try {
            String mainFxmlPath = "src/modules/sidebar/sidebar.fxml";
            mainLayout = FXMLLoader.load(new File(mainFxmlPath).toURI().toURL());

            String cssPath = new File("src/modules/dashboard/css/dashboard.css").toURI().toString();
            if (!primaryScene.getStylesheets().contains(cssPath)) {
                primaryScene.getStylesheets().add(cssPath);
            }

            primaryScene.setRoot(mainLayout);
            navigateTo("src/modules/dashboard/view/dashboard.fxml");

        } catch (Exception e) {
            System.err.println("[MainApp] Gagal memuat MainLayout: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Mengganti Konten Utama (Untuk file FXML)
    public static void navigateTo(String fxmlPath) {
        try {
            Parent content = FXMLLoader.load(new File(fxmlPath).toURI().toURL());
            if (mainLayout != null) {
                mainLayout.setCenter(content);
            }
        } catch (Exception e) {
            System.err.println("[MainApp] Gagal memuat halaman: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Navigasi konten utama yang pake view javafx
    public static void navigateToView(Node view) {
        if (mainLayout != null) {
            mainLayout.setCenter(view);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}