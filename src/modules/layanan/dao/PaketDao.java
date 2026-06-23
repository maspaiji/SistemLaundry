package modules.layanan.dao; 

import database.DatabaseConnection;
import modules.layanan.model.PaketLaundry; 
import java.sql.*;
import java.util.ArrayList;

public class PaketDao {

    // CREATE
    public void tambahPaket(PaketLaundry paket) {
        String sql = "INSERT INTO paket_laundry (nama_paket, jenis_paket, harga, estimasi_hari, deskripsi) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, paket.getNamaPaket());
            pstmt.setString(2, paket.getJenisPaket());
            pstmt.setDouble(3, paket.getHarga());
            pstmt.setInt(4, paket.getEstimasiHari());
            pstmt.setString(5, paket.getDeskripsi());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // READ & SEARCH
    public ArrayList<PaketLaundry> ambilSemuaPaket(String keyword) {
        ArrayList<PaketLaundry> daftarPaket = new ArrayList<>();
        String sql = "SELECT * FROM paket_laundry WHERE nama_paket LIKE ? OR jenis_paket LIKE ?";
        try (Connection conn = DatabaseConnection.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + keyword + "%");
            pstmt.setString(2, "%" + keyword + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                daftarPaket.add(new PaketLaundry(
                    rs.getInt("id_paket"),
                    rs.getString("nama_paket"),
                    rs.getString("jenis_paket"),
                    rs.getDouble("harga"),
                    rs.getInt("estimasi_hari"),
                    rs.getString("deskripsi")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return daftarPaket;
    }

    // UPDATE
    public void updatePaket(PaketLaundry paket) {
        String sql = "UPDATE paket_laundry SET nama_paket=?, jenis_paket=?, harga=?, estimasi_hari=?, deskripsi=? WHERE id_paket=?";
        try (Connection conn = DatabaseConnection.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, paket.getNamaPaket());
            pstmt.setString(2, paket.getJenisPaket());
            pstmt.setDouble(3, paket.getHarga());
            pstmt.setInt(4, paket.getEstimasiHari());
            pstmt.setString(5, paket.getDeskripsi());
            pstmt.setInt(6, paket.getIdPaket());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // DELETE
    public void hapusPaket(int idPaket) {
        String sql = "DELETE FROM paket_laundry WHERE id_paket=?";
        try (Connection conn = DatabaseConnection.connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idPaket);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}