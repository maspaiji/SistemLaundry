package modules.login.controller;

import app.MainApp;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import modules.login.dao.UserDAO;
import modules.login.model.User;
import utils.SessionManager; // Sudah diaktifkan agar bisa menyimpan sesi login

public class LoginController {

        // 1. NAMA VARIABEL BAHASA INDONESIA YANG MUDAH DIPAHAMI
        @FXML
        private TextField kolomUsername;

        @FXML
        private PasswordField kolomPassword;

        @FXML
        private Label labelPesan;

        // Membuat objek DAO untuk penghubung ke database
        private UserDAO daoUser = new UserDAO();

        // 2. NAMA METHOD JUGA DIUBAH (Jangan lupa ubah onAction di FXML)
        @FXML
        public void prosesLogin() {

                // Ambil teks yang diketik oleh pengguna di layar
                String isianUsername = kolomUsername.getText();
                String isianPassword = kolomPassword.getText();

                // Bersihkan pesan error sebelumnya
                labelPesan.setText("");

                // Pengecekan 1: Apakah ada kolom yang dibiarkan kosong?
                if (isianUsername.isEmpty() || isianPassword.isEmpty()) {
                        labelPesan.setStyle("-fx-text-fill: #facc15;"); // Warna kuning
                        labelPesan.setText("Username dan password wajib diisi!");
                        return; // Hentikan proses, jangan lanjut ke database
                }

                // Pengecekan 2: Minta DAO mencari data ke database
                User userYangLogin = daoUser.login(isianUsername, isianPassword);

                // Jika datanya ketemu di database (tidak null)
                if (userYangLogin != null) {

                        // Pengecekan 3: Apakah akun karyawan ini masih aktif?
                        if (userYangLogin.isAktif() == false) {
                                labelPesan.setStyle("-fx-text-fill: #ef4444;"); // Warna merah
                                labelPesan.setText("Maaf, akun Anda sudah dinonaktifkan!");
                                return; // Hentikan proses masuk
                        }

                        // Jika semuanya aman (username/pass benar dan akun aktif)
                        labelPesan.setStyle("-fx-text-fill: #22c55e;"); // Warna hijau
                        labelPesan.setText("Login berhasil!");

                        // ── INI BAGIAN PALING PENTING ──
                        // Titipkan data karyawan ini ke SessionManager supaya diingat oleh sistem
                        SessionManager.setUserLogin(userYangLogin);

                        // Pindah ke halaman utama (Sidebar & Dashboard)
                        MainApp.loadMainLayout();

                } else {
                        // Jika tidak ketemu di database (berarti salah ketik username/password)
                        labelPesan.setStyle("-fx-text-fill: #ef4444;"); // Warna merah
                        labelPesan.setText("Username atau password salah!");
                }
        }
}