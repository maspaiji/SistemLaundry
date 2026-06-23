package utils;

import modules.transaksi.model.DetailTransaksi;
import modules.transaksi.model.Transaksi;
import java.time.format.DateTimeFormatter;

/**
 * Library khusus untuk membuat teks nota transaksi laundry.
 * Dibuat sendiri tanpa library luar.
 */
public class NotaGenerator {

  // Info usaha - bisa diganti sesuai nama laundry
  private static final String NAMA_USAHA = "LAUNDRY BERSIH";
  private static final String ALAMAT_USAHA = "Jl. Contoh No. 1, Kota";
  private static final String TELP_USAHA = "081234567890";
  private static final int LEBAR = 40; // lebar nota dalam karakter

  private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

  /**
   * Generate teks nota lengkap dari data transaksi.
   * Dipanggil dari controller untuk ditampilkan atau disimpan.
   */
  public static String generate(Transaksi t) {
    StringBuilder nota = new StringBuilder();

    // ── HEADER ──────────────────────────────────
    nota.append(tengah(NAMA_USAHA)).append("\n");
    nota.append(tengah(ALAMAT_USAHA)).append("\n");
    nota.append(tengah("Telp: " + TELP_USAHA)).append("\n");
    nota.append(garis()).append("\n");

    // ── INFO TRANSAKSI ───────────────────────────
    nota.append(baris("No", t.getNoTransaksi())).append("\n");
    nota.append(baris("Tanggal",
        t.getTglMasuk() != null
            ? t.getTglMasuk().format(FMT)
            : "-"))
        .append("\n");
    nota.append(baris("Pelanggan",
        t.getNamaPelanggan())).append("\n");
    nota.append(baris("No. HP",
        t.getPelanggan() != null
            ? t.getPelanggan().getNoHp()
            : "-"))
        .append("\n");
    nota.append(baris("Est. Selesai",
        t.getTglSelesai() != null
            ? t.getTglSelesai().format(FMT)
            : "-"))
        .append("\n");
    nota.append(garis()).append("\n");

    // ── DETAIL LAYANAN ───────────────────────────
    nota.append(tengah("-- DETAIL LAYANAN --")).append("\n\n");

    for (DetailTransaksi d : t.getDetails()) {
      nota.append(d.getNamaLayanan()).append("\n");
      nota.append(baris(
          "  " + d.getBeratKg() + " kg x Rp "
              + rupiah(d.getHargaPerKg()),
          "Rp " + rupiah(d.getSubtotal()))).append("\n");
    }

    nota.append(garis()).append("\n");

    // ── PEMBAYARAN ───────────────────────────────
    nota.append(baris("TOTAL",
        "Rp " + rupiah(t.getTotalHarga()))).append("\n");
    nota.append(baris("Bayar",
        "Rp " + rupiah(t.getNominalBayar()))).append("\n");
    nota.append(baris("Kembali",
        "Rp " + rupiah(t.getKembalian()))).append("\n");

    // ── CATATAN ──────────────────────────────────
    if (t.getCatatan() != null && !t.getCatatan().isEmpty()) {
      nota.append(garis()).append("\n");
      nota.append("Catatan:\n");
      nota.append(t.getCatatan()).append("\n");
    }

    // ── FOOTER ───────────────────────────────────
    nota.append(garis()).append("\n");
    nota.append(tengah("Terima kasih!")).append("\n");
    nota.append(tengah("Tunjukkan nota saat pengambilan")).append("\n");

    return nota.toString();
  }

  // ── Helper: buat garis pemisah ───────────────────────────
  public static String garis() {
    return "-".repeat(LEBAR);
  }

  // ── Helper: teks di tengah ───────────────────────────────
  public static String tengah(String teks) {
    if (teks.length() >= LEBAR)
      return teks;
    int spasi = (LEBAR - teks.length()) / 2;
    return " ".repeat(spasi) + teks;
  }

  // ── Helper: baris label kiri, nilai kanan ────────────────
  public static String baris(String label, String nilai) {
    int sisaSpasi = LEBAR - label.length() - nilai.length();
    if (sisaSpasi < 1)
      sisaSpasi = 1;
    return label + " ".repeat(sisaSpasi) + nilai;
  }

  // ── Helper: format angka ke Rupiah ───────────────────────
  public static String rupiah(double angka) {
    return String.format("%,.0f", angka);
  }
}