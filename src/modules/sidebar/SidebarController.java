package modules.sidebar;

import app.MainApp;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import java.util.Arrays;
import java.util.List;

import modules.login.controller.UserController;
import modules.login.model.User; // Mengambil model User
import modules.login.view.UserView;
import modules.pelanggan.view.PelangganView;
import utils.SessionManager; // Mengambil SessionManager

public class SidebarController {

    // 1. Tambahkan btnUser ke daftar deklarasi
    @FXML
    private Button btnDashboard, btnPelanggan, btnLayanan, btnTransaksi, btnLaporan, btnUser;

    // 2. Deklarasi Label untuk Profil User
    @FXML
    private Label lblNama, lblRole;

    private List<Button> allMenus;

    @FXML
    public void initialize() {
        // Masukkan btnUser ke dalam list agar ikut ter-reset warnanya nanti
        allMenus = Arrays.asList(btnDashboard, btnPelanggan, btnLayanan, btnTransaksi, btnLaporan,
                btnUser);

        // Supaya saat pertama buka, tombol Dashboard langsung menyala
        setMenuAktif(btnDashboard);

        // Panggil method untuk menampilkan nama dan role
        tampilkanProfil();
    }

    // Method untuk mengambil data dari SessionManager dan menaruhnya ke Label
    private void tampilkanProfil() {
        User userLogin = SessionManager.getUserLogin();

        if (userLogin != null) {
            lblNama.setText(userLogin.getNama());

            // Mengubah huruf pertama role menjadi kapital (admin -> Admin)
            String roleSistem = userLogin.getRole();
            if (roleSistem != null && !roleSistem.isEmpty()) {
                roleSistem = roleSistem.substring(0, 1).toUpperCase() + roleSistem.substring(1).toLowerCase();
            }
            lblRole.setText(roleSistem);
        } else {
            // Jaga-jaga kalau data kosong
            lblNama.setText("Tamu");
            lblRole.setText("-");
        }
    }

    @FXML
    private void keDashboard() {
        MainApp.navigateTo("src/modules/dashboard/view/dashboard.fxml");
        setMenuAktif(btnDashboard);
    }

    @FXML
    private void kePelanggan() {
        PelangganView view = new PelangganView();

        // 2. Ambil layout VBox dari view menggunakan method createView()
        javafx.scene.layout.VBox halamanPelanggan = view.createView();

        // 3. Tampilkan ke layar utama menggunakan method navigasi JavaFX murni
        MainApp.navigateToView(halamanPelanggan);

        // 4. Update warna tombol aktif
        setMenuAktif(btnPelanggan);
    }

    @FXML
    private void keLayanan() {
        MainApp.navigateTo("src/modules/layanan/view/Paket_Laundry.fxml");
        setMenuAktif(btnLayanan);
    }

    @FXML
    private void keTransaksi() {
        MainApp.navigateTo("src/resources/fxml/Transaksi.fxml");
        setMenuAktif(btnTransaksi);
    }

    @FXML
    private void keLaporan() {
        // MainApp.navigateTo("src/resources/fxml/Laporan.fxml");
        setMenuAktif(btnLaporan);
    }

    @FXML
    private void keUser() {
        // Ambil data user yang sedang login
        User userLogin = SessionManager.getUserLogin();

        // Cek apakah user ini punya hak akses (method ini bernilai 'true' untuk Admin,
        // dan 'false' untuk Kasir)
        if (userLogin != null && userLogin.kelolaUser()) {

            // 1. BUAT VIEW BARU (Java Murni)
            UserView viewManajemen = new UserView();

            // 2. BUAT CONTROLLER BARU DAN SAMBUNGKAN KE VIEW
            new UserController(viewManajemen);

            // Jika dia Admin, izinkan masuk
            MainApp.navigateToView(viewManajemen);
            setMenuAktif(btnUser);

        } else {
            // Jika dia Kasir, tampilkan pop-up peringatan!
            Alert peringatan = new Alert(AlertType.WARNING);
            peringatan.setTitle("Akses Ditolak");
            peringatan.setHeaderText(null);
            peringatan.setContentText("Maaf, hanya Administrator yang boleh mengakses Manajemen User.");
            peringatan.showAndWait();
        }
    }

    @FXML
    private void keLogout() {
        // 4. Bersihkan session agar tidak ada data yang tertinggal setelah logout
        SessionManager.setUserLogin(null);
        MainApp.showFullScreen("src/modules/login/view/Login.fxml");
    }

    // Method helper untuk mengubah warna tombol yang diklik
    private void setMenuAktif(Button menu) {
        // Kembalikan semua menu ke gaya standar (transparan, teks abu-abu)
        for (Button b : allMenus) {
            b.setStyle(
                    "-fx-background-color: transparent; -fx-text-fill: #ccdaf0; -fx-font-size: 15px; -fx-alignment: center-left; -fx-padding: 13 18; -fx-background-radius: 8; -fx-cursor: hand;");
        }

        // Ubah menu yang sedang diklik menjadi aktif (merah terang & bold)
        if (menu != null) {
            menu.setStyle(
                    "-fx-background-color: #eb2525; -fx-text-fill: #ffefef; -fx-font-size: 15px; -fx-font-weight: bold; -fx-alignment: center-left; -fx-padding: 13 18; -fx-background-radius: 8; -fx-cursor: hand;");
        }
    }
}