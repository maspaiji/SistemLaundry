package modules.transaksi.dao;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import database.DatabaseConnection;
import modules.layanan.model.Layanan;
import modules.login.model.Admin;
import modules.login.model.Kasir;
import modules.login.model.User;
import modules.pelanggan.model.Pelanggan;
import modules.transaksi.model.*;

/**
 * DAO untuk tabel transaksi dan detail_transaksi. Semua query ke database untuk
 * modul transaksi ada di sini.
 */
public class TransaksiDAO {

  private final Connection conn;

  public TransaksiDAO() {
    this.conn = DatabaseConnection.connect();
  }

  // ─── Helper Umum ──────────────────────────────────────────────────────────

  /**
   * Helper pembantu untuk menjalankan SELECT yang mengembalikan List<Transaksi>.
   * Tujuan: menghindari penulisan try-catch berulang di setiap method READ.
   *
   * @param sql    Query SQL dengan tanda tanya (?) sebagai placeholder
   * @param params Nilai-nilai yang mengisi tanda tanya secara berurutan
   */
  private List<Transaksi> query(String sql, Object... params) {
    List<Transaksi> list = new ArrayList<>();
    try (PreparedStatement stmt = conn.prepareStatement(sql)) {
      for (int i = 0; i < params.length; i++) {
        stmt.setObject(i + 1, params[i]);
      }
      ResultSet rs = stmt.executeQuery();
      while (rs.next())
        list.add(mapRow(rs));
    } catch (SQLException e) {
      System.err.println("[DAO] Query gagal: " + e.getMessage());
    }
    return list;
  }

  // SQL dasar yang dipakai bersama oleh semua method READ transaksi
  private static final String SQL_SELECT_TRANSAKSI = """
      SELECT t.*, p.nama, p.no_hp, p.alamat, u.username, u.role
      FROM transaksi t
      JOIN pelanggan p ON t.id_pelanggan = p.id
      JOIN users u     ON t.id_user = u.id
      """;

  // ─── CREATE ──────────────────────────────────────────────────────────────

  /**
   * Simpan transaksi baru beserta semua detail-nya ke database. Menggunakan
   * transaction — jika ada yang gagal, semua dibatalkan (rollback).
   *
   * @return ID transaksi yang baru disimpan, atau -1 jika gagal
   */
  public int simpan(Transaksi transaksi) {
    String sqlTransaksi = """
        INSERT INTO transaksi
            (no_transaksi, id_pelanggan, id_user, tgl_masuk,
             tgl_selesai, total_harga, nominal_bayar, kembalian,
             status, catatan)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;

    String sqlDetail = """
        INSERT INTO detail_transaksi
            (id_transaksi, id_layanan, berat_kg, subtotal, status, tgl_selesai)
        VALUES (?, ?, ?, ?, ?, ?)
        """;

    try {
      conn.setAutoCommit(false);

      // 1. Simpan header transaksi
      PreparedStatement stmtT = conn.prepareStatement(sqlTransaksi, Statement.RETURN_GENERATED_KEYS);
      stmtT.setString(1, transaksi.getNoTransaksi());
      stmtT.setInt(2, transaksi.getPelanggan().getId());
      stmtT.setInt(3, transaksi.getUser().getId());
      stmtT.setDate(4, Date.valueOf(transaksi.getTglMasuk()));
      stmtT.setDate(5, transaksi.getTglSelesai() != null ? Date.valueOf(transaksi.getTglSelesai()) : null);
      stmtT.setDouble(6, transaksi.getTotalHarga());
      stmtT.setDouble(7, transaksi.getNominalBayar());
      stmtT.setDouble(8, transaksi.getKembalian());
      stmtT.setString(9, transaksi.getStatus().name().toLowerCase());
      stmtT.setString(10, transaksi.getCatatan());
      stmtT.executeUpdate();

      // Ambil ID yang baru dibuat oleh database
      ResultSet keys = stmtT.getGeneratedKeys();
      if (!keys.next())
        throw new SQLException("Gagal mendapatkan ID transaksi");
      int idTransaksi = keys.getInt(1);
      transaksi.setId(idTransaksi);

      // 2. Simpan semua detail layanan sekaligus (batch)
      PreparedStatement stmtD = conn.prepareStatement(sqlDetail);
      for (DetailTransaksi d : transaksi.getDetails()) {
        stmtD.setInt(1, idTransaksi);
        stmtD.setInt(2, d.getLayanan().getId());
        stmtD.setDouble(3, d.getBeratKg());
        stmtD.setDouble(4, d.getSubtotal());
        stmtD.setString(5, d.getStatus().name().toLowerCase());
        stmtD.setDate(6, d.getTglSelesai() != null ? Date.valueOf(d.getTglSelesai()) : null);
        stmtD.addBatch();
      }
      stmtD.executeBatch();

      conn.commit();
      return idTransaksi;

    } catch (SQLException e) {
      try {
        conn.rollback();
      } catch (SQLException ignored) {
      }
      System.err.println("[DAO] Gagal simpan transaksi: " + e.getMessage());
      return -1;
    } finally {
      try {
        conn.setAutoCommit(true);
      } catch (SQLException ignored) {
      }
    }
  }

  // ─── READ ─────────────────────────────────────────────────────────────────

  /** Ambil semua transaksi, diurutkan dari yang terbaru */
  public List<Transaksi> getAll() {
    return query(SQL_SELECT_TRANSAKSI + "ORDER BY t.created_at DESC");
  }

  /** Filter transaksi berdasarkan status */
  public List<Transaksi> getByStatus(StatusTransaksi status) {
    return query(SQL_SELECT_TRANSAKSI + "WHERE t.status = ? ORDER BY t.created_at DESC",
        status.name().toLowerCase());
  }

  /** Filter transaksi dalam rentang tanggal masuk */
  public List<Transaksi> getByTanggal(LocalDate dari, LocalDate sampai) {
    return query(SQL_SELECT_TRANSAKSI + "WHERE t.tgl_masuk BETWEEN ? AND ? ORDER BY t.tgl_masuk DESC",
        Date.valueOf(dari), Date.valueOf(sampai));
  }

  /** Cari transaksi berdasarkan nomor transaksi, nama pelanggan, atau no. HP */
  public List<Transaksi> cari(String keyword) {
    String kw = "%" + keyword + "%";
    return query(
        SQL_SELECT_TRANSAKSI
            + "WHERE t.no_transaksi LIKE ? OR p.nama LIKE ? OR p.no_hp LIKE ? ORDER BY t.created_at DESC",
        kw, kw, kw);
  }

  /**
   * Ambil satu transaksi berdasarkan ID, lengkap dengan detail layanannya.
   * Mengembalikan null jika tidak ditemukan.
   */
  public Transaksi getById(int id) {
    List<Transaksi> hasil = query(SQL_SELECT_TRANSAKSI + "WHERE t.id = ?", id);
    if (hasil.isEmpty())
      return null;

    Transaksi t = hasil.get(0);
    t.setDetails(getDetailByTransaksiId(id)); // muat detail layanannya
    return t;
  }

  /** Ambil semua detail layanan untuk satu transaksi */
  public List<DetailTransaksi> getDetailByTransaksiId(int idTransaksi) {
    List<DetailTransaksi> list = new ArrayList<>();
    String sql = """
        SELECT dt.*, l.nama_layanan, l.harga_per_kg, l.estimasi_hari, l.is_active
        FROM detail_transaksi dt
        JOIN layanan l ON dt.id_layanan = l.id
        WHERE dt.id_transaksi = ?
        """;

    try (PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setInt(1, idTransaksi);
      ResultSet rs = stmt.executeQuery();
      while (rs.next()) {
        Layanan layanan = new Layanan(rs.getInt("id_layanan"), rs.getString("nama_layanan"),
            rs.getDouble("harga_per_kg"), rs.getInt("estimasi_hari"), rs.getBoolean("is_active"));

        Date tglRaw = rs.getDate("tgl_selesai");
        LocalDate tglSelesai = tglRaw != null ? tglRaw.toLocalDate() : null;

        list.add(new DetailTransaksi(rs.getInt("id"), idTransaksi, layanan, rs.getDouble("berat_kg"),
            rs.getDouble("subtotal"), StatusTransaksi.fromString(rs.getString("status")), tglSelesai));
      }
    } catch (SQLException e) {
      System.err.println("[DAO] Gagal ambil detail transaksi: " + e.getMessage());
    }
    return list;
  }

  /**
   * Generate nomor transaksi final dari database. Format: TRX-YYYYMMDD-001,
   * TRX-YYYYMMDD-002, dst.
   */
  public String generateNoTransaksi() {
    String prefix = "TRX-" + LocalDate.now().toString().replace("-", "") + "-";
    String sql = "SELECT COUNT(*) FROM transaksi WHERE no_transaksi LIKE ?";

    try (PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setString(1, prefix + "%");
      ResultSet rs = stmt.executeQuery();
      if (rs.next()) {
        int urutan = rs.getInt(1) + 1;
        return String.format("%s%03d", prefix, urutan);
      }
    } catch (SQLException e) {
      System.err.println("[DAO] Gagal generate nomor transaksi: " + e.getMessage());
    }
    return prefix + "001"; // fallback jika query gagal
  }

  // ─── UPDATE ───────────────────────────────────────────────────────────────

  /** Update status transaksi induk */
  public boolean updateStatus(int idTransaksi, StatusTransaksi statusBaru) {
    return eksekusi("UPDATE transaksi SET status = ? WHERE id = ?", statusBaru.name().toLowerCase(), idTransaksi);
  }

  /** Update status satu detail layanan */
  public boolean updateStatusDetail(int idDetail, StatusTransaksi statusBaru) {
    return eksekusi("UPDATE detail_transaksi SET status = ? WHERE id = ?", statusBaru.name().toLowerCase(),
        idDetail);
  }

  /**
   * Cek apakah semua detail transaksi sudah selesai. Jika ya, otomatis update
   * status transaksi induk menjadi SELESAI.
   */
  public void cekDanUpdateStatusInduk(int idTransaksi) {
    String sql = """
        SELECT COUNT(*) AS total,
               SUM(CASE WHEN status IN ('selesai','diambil') THEN 1 ELSE 0 END) AS sudahSelesai
        FROM detail_transaksi
        WHERE id_transaksi = ?
        """;

    try (PreparedStatement stmt = conn.prepareStatement(sql)) {
      stmt.setInt(1, idTransaksi);
      ResultSet rs = stmt.executeQuery();
      if (rs.next()) {
        int total = rs.getInt("total");
        int sudahSelesai = rs.getInt("sudahSelesai");
        if (total > 0 && total == sudahSelesai) {
          updateStatus(idTransaksi, StatusTransaksi.SELESAI);
        }
      }
    } catch (SQLException e) {
      System.err.println("[DAO] Gagal cek status induk: " + e.getMessage());
    }
  }

  /** Batalkan transaksi — ubah status ke DIBATALKAN */
  public boolean batalkan(int idTransaksi) {
    return updateStatus(idTransaksi, StatusTransaksi.DIBATALKAN);
  }

  // ─── DELETE ───────────────────────────────────────────────────────────────

  /**
   * Hapus transaksi secara permanen dari database. Detail ikut terhapus otomatis
   * karena ON DELETE CASCADE. Hanya boleh dipanggil oleh Admin.
   */
  public boolean hapus(int idTransaksi) {
    return eksekusi("DELETE FROM transaksi WHERE id = ?", idTransaksi);
  }

  // ─── Helper Private ───────────────────────────────────────────────────────

  /**
   * Helper pembantu untuk menjalankan INSERT, UPDATE, atau DELETE. Mirip dengan
   * query(), tapi untuk operasi yang tidak mengembalikan data.
   *
   * @return true jika minimal 1 baris berhasil diubah
   */
  private boolean eksekusi(String sql, Object... params) {
    try (PreparedStatement stmt = conn.prepareStatement(sql)) {
      for (int i = 0; i < params.length; i++) {
        stmt.setObject(i + 1, params[i]);
      }
      return stmt.executeUpdate() > 0;
    } catch (SQLException e) {
      System.err.println("[DAO] Eksekusi gagal: " + e.getMessage());
      return false;
    }
  }

  /**
   * Konversi satu baris ResultSet menjadi object Transaksi. Dipanggil dari helper
   * query() setiap kali ada baris hasil SELECT.
   */
  private Transaksi mapRow(ResultSet rs) throws SQLException {
    Pelanggan pelanggan = new Pelanggan(rs.getInt("id_pelanggan"), rs.getString("nama"), rs.getString("no_hp"),
        rs.getString("alamat"), null);

    // Buat User sesuai role-nya (Admin atau Kasir)
    String role = rs.getString("role");
    User user = "admin".equalsIgnoreCase(role) ? new Admin(rs.getInt("id_user"), rs.getString("username"), "", true)
        : new Kasir(rs.getInt("id_user"), rs.getString("username"), "", true);

    Timestamp createdAtTs = rs.getTimestamp("created_at");
    LocalDateTime createdAt = createdAtTs != null ? createdAtTs.toLocalDateTime() : null;

    Date tglSelesaiRaw = rs.getDate("tgl_selesai");
    LocalDate tglSelesai = tglSelesaiRaw != null ? tglSelesaiRaw.toLocalDate() : null;

    return new Transaksi(rs.getInt("id"), rs.getString("no_transaksi"), pelanggan, user,
        rs.getDate("tgl_masuk").toLocalDate(), tglSelesai, rs.getDouble("total_harga"),
        rs.getDouble("nominal_bayar"), rs.getDouble("kembalian"),
        StatusTransaksi.fromString(rs.getString("status")), rs.getString("catatan"), createdAt);
  }
}