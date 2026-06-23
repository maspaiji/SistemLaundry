package controller;

import db.DatabaseConnection;
import model.Pelanggan;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PelangganController {

    // CREATE
    public boolean tambahPelanggan(Pelanggan p) {
        String sql = "INSERT INTO pelanggan (nama, telepon, status, alamat) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, p.getNama());
            stmt.setString(2, p.getTelepon());
            stmt.setString(3, p.getStatus());
            stmt.setString(4, p.getAlamat());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Tambah pelanggan error: " + e.getMessage());
        }
        return false;
    }

    // READ ALL
    public List<Pelanggan> getAllPelanggan() {
        List<Pelanggan> list = new ArrayList<>();
        String sql = "SELECT * FROM pelanggan ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Pelanggan p = new Pelanggan(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getString("telepon"),
                        rs.getString("status"),
                        rs.getString("alamat")
                );
                list.add(p);
            }
        } catch (SQLException e) {
            System.err.println("Get all pelanggan error: " + e.getMessage());
        }
        return list;
    }

    // READ with SEARCH
    public List<Pelanggan> searchPelanggan(String keyword) {
        List<Pelanggan> list = new ArrayList<>();
        String sql = "SELECT * FROM pelanggan WHERE nama LIKE ? OR telepon LIKE ? OR alamat LIKE ? OR status LIKE ? ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String kw = "%" + keyword + "%";
            stmt.setString(1, kw);
            stmt.setString(2, kw);
            stmt.setString(3, kw);
            stmt.setString(4, kw);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Pelanggan p = new Pelanggan(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getString("telepon"),
                        rs.getString("status"),
                        rs.getString("alamat")
                );
                list.add(p);
            }
        } catch (SQLException e) {
            System.err.println("Search pelanggan error: " + e.getMessage());
        }
        return list;
    }

    // UPDATE
    public boolean updatePelanggan(Pelanggan p) {
        String sql = "UPDATE pelanggan SET nama = ?, telepon = ?, status = ?, alamat = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, p.getNama());
            stmt.setString(2, p.getTelepon());
            stmt.setString(3, p.getStatus());
            stmt.setString(4, p.getAlamat());
            stmt.setInt(5, p.getId());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Update pelanggan error: " + e.getMessage());
        }
        return false;
    }

    // DELETE
    public boolean deletePelanggan(int id) {
        String sql = "DELETE FROM pelanggan WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Delete pelanggan error: " + e.getMessage());
        }
        return false;
    }

    // COUNT
    public int countPelanggan() {
        String sql = "SELECT COUNT(*) FROM pelanggan";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Count pelanggan error: " + e.getMessage());
        }
        return 0;
    }
}
