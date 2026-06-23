package utils;

import modules.login.model.User;

public class SessionManager {

    // Atribut wajib menggunakan 'static' agar datanya menempel di class dan
    // nilainya tidak hilang/berubah saat kita berpindah-pindah halaman.
    private static User userLogin;

    // Fungsi untuk MENYIMPAN data user saat berhasil login
    public static void setUserLogin(User user) {
        userLogin = user;
    }

    // Fungsi untuk MENGAMBIL data user yang sedang aktif
    public static User getUserLogin() {
        return userLogin;
    }
}