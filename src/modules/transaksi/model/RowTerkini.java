package model;

/**
 * Class untuk satu baris di tabel Transaksi Terkini.
 * Satu baris mewakili SATU layanan dari satu transaksi.
 *
 * Contoh: Budi ambil Reguler + Setrika → 2 baris di tabel.
 */
public class RowTerkini {

  private Transaksi transaksi; // data induk transaksi
  private DetailTransaksi detail; // data layanan ini

  public RowTerkini(Transaksi transaksi, DetailTransaksi detail) {
    this.transaksi = transaksi;
    this.detail = detail;
  }

  // Getter
  public Transaksi getTransaksi() {
    return transaksi;
  }

  public DetailTransaksi getDetail() {
    return detail;
  }

  // Helper shortcut — supaya controller lebih ringkas
  public String getNoTransaksi() {
    return transaksi.getNoTransaksi();
  }

  public String getNamaPelanggan() {
    return transaksi.getNamaPelanggan();
  }

  public String getNamaLayanan() {
    return detail.getNamaLayanan();
  }

  public double getBeratKg() {
    return detail.getBeratKg();
  }

  public double getSubtotal() {
    return detail.getSubtotal();
  }

  public StatusTransaksi getStatusDetail() {
    return detail.getStatus();
  }

  public int getIdDetail() {
    return detail.getId();
  }

  public int getIdTransaksi() {
    return transaksi.getId();
  }

  public java.time.LocalDate getTglSelesaiDetail() {
    return detail.getTglSelesai();
  }
}