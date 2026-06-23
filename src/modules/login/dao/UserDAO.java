package modules.login.dao;

import database.DatabaseConnection;
import modules.login.model.User;
import modules.login.model.Admin;
import modules.login.model.Kasir;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public User login(String username, String password) {

        User user = null;

        String sql = """
                SELECT * FROM users
                WHERE username = ?
                AND password = ?
                LIMIT 1
                """;

        try (
                Connection conn = DatabaseConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                int id = rs.getInt("id");
                String namaDb = rs.getString("nama");
                String usernameDb = rs.getString("username");
                String passwordDb = rs.getString("password");
                String roleDb = rs.getString("role");
                String noHp = rs.getString("no_hp");
                String alamat = rs.getString("alamat");
                boolean aktif = rs.getBoolean("is_active");

                if (roleDb.equalsIgnoreCase("admin")) {
                    user = new Admin(id, namaDb, usernameDb, passwordDb, noHp, alamat, aktif);
                } else if (roleDb.equalsIgnoreCase("kasir")) {
                    user = new Kasir(id, namaDb, usernameDb, passwordDb, noHp, alamat, aktif);
                }
            }

        } catch (Exception e) {
            System.out.println("Terjadi error saat proses login: " + e.getMessage());
            e.printStackTrace();
        }

        return user;
    }

    // 1. FUNGSI READ (Membaca semua data user untuk ditampilkan di tabel)
    public List<User> ambilSemuaUser() {
        List<User> daftarUser = new ArrayList<>();
        String sql = "SELECT * FROM users";

        try (Connection conn = DatabaseConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String nama = rs.getString("nama");
                String username = rs.getString("username");
                String password = rs.getString("password");
                String role = rs.getString("role");
                String noHp = rs.getString("no_hp");
                String alamat = rs.getString("alamat");
                boolean aktif = rs.getBoolean("is_active");

                // Penerapan Polymorphism lagi!
                if (role.equalsIgnoreCase("admin")) {
                    daftarUser.add(new Admin(id, nama, username, password, noHp, alamat, aktif));
                } else {
                    daftarUser.add(new Kasir(id, nama, username, password, noHp, alamat, aktif));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return daftarUser;
    }

    // 2. FUNGSI CREATE (Menambah karyawan baru)
    public boolean tambahUser(User user) {
        String sql = "INSERT INTO users (nama, username, password, role, no_hp, alamat, is_active) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getNama());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getNoHp());
            ps.setString(6, user.getAlamat());
            ps.setBoolean(7, user.isAktif());

            return ps.executeUpdate() > 0; // Mengembalikan true jika berhasil
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 3. FUNGSI UPDATE (Mengubah data karyawan)
    public boolean ubahUser(User user) {
        String sql = "UPDATE users SET nama=?, username=?, password=?, role=?, no_hp=?, alamat=?, is_active=? WHERE id=?";
        try (Connection conn = DatabaseConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getNama());
            ps.setString(2, user.getUsername());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getNoHp());
            ps.setString(6, user.getAlamat());
            ps.setBoolean(7, user.isAktif());
            ps.setInt(8, user.getId()); // ID ditaruh di akhir untuk WHERE

            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // 4. FUNGSI DELETE (Menghapus karyawan berdasarkan ID)
    public boolean hapusUser(int idUser) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DatabaseConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idUser);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}