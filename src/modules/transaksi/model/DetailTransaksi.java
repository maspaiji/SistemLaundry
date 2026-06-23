package model;

import java.time.LocalDate;

/**
 * Satu baris item layanan dalam transaksi. Setiap detail punya status &
 * estimasi selesai sendiri.
 */
public class DetailTransaksi {

    private int id;
    private int idTransaksi;
    private Layanan layanan;
    private double beratKg;
    private double subtotal;

    // Setiap detail punya status & estimasi sendiri
    private StatusTransaksi status;
    private LocalDate tglSelesai;

    // Constructor untuk input baru (belum disimpan)
    public DetailTransaksi(Layanan layanan, double beratKg) {
        this.layanan = layanan;
        this.beratKg = beratKg;
        this.subtotal = hitungSubtotal();
        this.status = StatusTransaksi.MASUK;
        // Estimasi dari hari ini + estimasi hari layanan
        this.tglSelesai = LocalDate.now().plusDays(layanan.getEstimasiHari());
    }

    // Constructor lengkap (dari database)
    public DetailTransaksi(int id, int idTransaksi, Layanan layanan, double beratKg, double subtotal,
            StatusTransaksi status, LocalDate tglSelesai) {
        this.id = id;
        this.idTransaksi = idTransaksi;
        this.layanan = layanan;
        this.beratKg = beratKg;
        this.subtotal = subtotal;
        this.status = status != null ? status : StatusTransaksi.MASUK;
        this.tglSelesai = tglSelesai;
    }

    // Hitung subtotal = berat x harga per kg
    public double hitungSubtotal() {
        if (layanan != null) {
            this.subtotal = beratKg * layanan.getHargaPerKg();
        }
        return this.subtotal;
    }

    /**
     * Update status ke tahap berikutnya. Mengembalikan false jika sudah final.
     */
    public boolean nextStatus() {
        StatusTransaksi next = status.getNext();
        if (next != null) {
            this.status = next;
            return true;
        }
        return false;
    }

    /**
     * Cek apakah layanan ini sudah selesai (SELESAI atau DIAMBIL).
     */
    public boolean isSelesai() {
        return status == StatusTransaksi.SELESAI || status == StatusTransaksi.DIAMBIL;
    }

    // Getters & Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(int id) {
        this.idTransaksi = id;
    }

    public Layanan getLayanan() {
        return layanan;
    }

    public void setLayanan(Layanan l) {
        this.layanan = l;
        hitungSubtotal();
    }

    public double getBeratKg() {
        return beratKg;
    }

    public void setBeratKg(double b) {
        this.beratKg = b;
        hitungSubtotal();
    }

    public double getSubtotal() {
        return subtotal;
    }

    public StatusTransaksi getStatus() {
        return status;
    }

    public void setStatus(StatusTransaksi s) {
        this.status = s;
    }

    public LocalDate getTglSelesai() {
        return tglSelesai;
    }

    public void setTglSelesai(LocalDate t) {
        this.tglSelesai = t;
    }

    // Helper untuk tampil di tabel
    public String getNamaLayanan() {
        return layanan != null ? layanan.getNamaLayanan() : "-";
    }

    public double getHargaPerKg() {
        return layanan != null ? layanan.getHargaPerKg() : 0;
    }

    public String getStatusLabel() {
        return status != null ? status.getLabel() : "-";
    }

    @Override
    public String toString() {
        return getNamaLayanan() + " | " + beratKg + "kg | " + status.getLabel();
    }
}