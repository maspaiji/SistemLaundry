package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Transaksi {

    // ─── Fields ───────────────────────────────────────────────────────────────

    private int id;
    private String noTransaksi;
    private Pelanggan pelanggan;
    private User user;
    private LocalDate tglMasuk;
    private LocalDate tglSelesai;
    private double totalHarga;
    private double nominalBayar;
    private double kembalian;
    private StatusTransaksi status;
    private String catatan;
    private LocalDateTime createdAt;

    private List<DetailTransaksi> details = new ArrayList<>();

    // ─── Constructor ──────────────────────────────────────────────────────────

    /** Constructor untuk transaksi BARU (belum disimpan ke database) */
    public Transaksi(Pelanggan pelanggan, User user) {
        this.pelanggan = pelanggan;
        this.user = user;
        this.tglMasuk = LocalDate.now();
        this.status = StatusTransaksi.MASUK;
        this.noTransaksi = generateNoTransaksi();
    }

    /** Constructor lengkap untuk data yang DIAMBIL dari database */
    public Transaksi(int id, String noTransaksi, Pelanggan pelanggan, User user, LocalDate tglMasuk,
            LocalDate tglSelesai, double totalHarga, double nominalBayar, double kembalian, StatusTransaksi status,
            String catatan, LocalDateTime createdAt) {
        this.id = id;
        this.noTransaksi = noTransaksi;
        this.pelanggan = pelanggan;
        this.user = user;
        this.tglMasuk = tglMasuk;
        this.tglSelesai = tglSelesai;
        this.totalHarga = totalHarga;
        this.nominalBayar = nominalBayar;
        this.kembalian = kembalian;
        this.status = status;
        this.catatan = catatan;
        this.createdAt = createdAt;
    }

    // ─── Business Logic ───────────────────────────────────────────────────────

    /**
     * Generate nomor transaksi sementara dari waktu sistem. Nomor final (urutan
     * dari DB) dihasilkan oleh TransaksiDAO.generateNoTransaksi().
     */
    public static String generateNoTransaksi() {
        String tanggal = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int urutan = (int) (System.currentTimeMillis() % 1000);
        return String.format("TRX-%s-%03d", tanggal, urutan);
    }

    /** Hitung ulang total dari semua detail, lalu simpan ke field totalHarga */
    public double hitungTotal() {
        totalHarga = 0;
        for (DetailTransaksi d : details) {
            totalHarga += d.getSubtotal();
        }
        return totalHarga;
    }

    /**
     * Hitung estimasi selesai = tanggal terlama dari semua detail layanan. Jika
     * tidak ada detail, default +1 hari dari tanggal masuk.
     */
    public LocalDate hitungEstimasiSelesai() {
        if (details == null || details.isEmpty()) {
            tglSelesai = tglMasuk.plusDays(1);
            return tglSelesai;
        }

        tglSelesai = tglMasuk; // mulai dari tglMasuk, cari yang paling akhir
        for (DetailTransaksi d : details) {
            if (d.getTglSelesai() != null && d.getTglSelesai().isAfter(tglSelesai)) {
                tglSelesai = d.getTglSelesai();
            }
        }
        return tglSelesai;
    }

    /**
     * Cek apakah semua layanan sudah selesai. Jika ya, otomatis update status
     * transaksi ke SELESAI.
     */
    public boolean cekSemuaSelesai() {
        if (details == null || details.isEmpty())
            return false;

        for (DetailTransaksi d : details) {
            if (!d.isSelesai())
                return false; // ada yang belum, langsung berhenti
        }

        status = StatusTransaksi.SELESAI; // semua selesai
        return true;
    }

    /** Tambah satu detail layanan, lalu hitung ulang total & estimasi */
    public void tambahDetail(DetailTransaksi detail) {
        details.add(detail);
        hitungTotal();
        hitungEstimasiSelesai();
    }

    /** Hapus satu detail layanan, lalu hitung ulang total & estimasi */
    public void hapusDetail(DetailTransaksi detail) {
        details.remove(detail);
        hitungTotal();
        hitungEstimasiSelesai();
    }

    /** Maju ke status berikutnya. Mengembalikan false jika sudah final. */
    public boolean nextStatus() {
        StatusTransaksi next = status.getNext();
        if (next != null) {
            status = next;
            return true;
        }
        return false;
    }

    /** Paksa status ke DIBATALKAN */
    public void batalkan() {
        status = StatusTransaksi.DIBATALKAN;
    }

    /** Cek apakah uang yang dibayar sudah cukup */
    public boolean isPembayaranCukup() {
        return nominalBayar >= totalHarga;
    }

    // ─── Getters & Setters ────────────────────────────────────────────────────

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNoTransaksi() {
        return noTransaksi;
    }

    public void setNoTransaksi(String no) {
        this.noTransaksi = no;
    }

    public Pelanggan getPelanggan() {
        return pelanggan;
    }

    public void setPelanggan(Pelanggan p) {
        this.pelanggan = p;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDate getTglMasuk() {
        return tglMasuk;
    }

    public void setTglMasuk(LocalDate t) {
        this.tglMasuk = t;
    }

    public LocalDate getTglSelesai() {
        return tglSelesai;
    }

    public void setTglSelesai(LocalDate t) {
        this.tglSelesai = t;
    }

    public double getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(double t) {
        this.totalHarga = t;
    }

    public double getNominalBayar() {
        return nominalBayar;
    }

    /**
     * Set nominal bayar sekaligus hitung kembalian secara otomatis. Tidak perlu
     * memanggil hitungKembalian() secara terpisah.
     */
    public void setNominalBayar(double n) {
        this.nominalBayar = n;
        this.kembalian = n - this.totalHarga; // langsung hitung di sini
    }

    /**
     * Versi eksplisit untuk dipanggil dari controller saat simpan. Mengembalikan
     * nilai kembalian agar bisa langsung dipakai.
     */
    public double hitungKembalian(double nominalBayar) {
        setNominalBayar(nominalBayar); // cukup delegasikan ke setter
        return this.kembalian;
    }

    public double getKembalian() {
        return kembalian;
    }

    public StatusTransaksi getStatus() {
        return status;
    }

    public void setStatus(StatusTransaksi s) {
        this.status = s;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime t) {
        this.createdAt = t;
    }

    public List<DetailTransaksi> getDetails() {
        return details;
    }

    /** Set daftar detail sekaligus hitung ulang total otomatis */
    public void setDetails(List<DetailTransaksi> d) {
        this.details = d;
        hitungTotal();
    }

    // ─── Helper label untuk tampil di UI ──────────────────────────────────────

    public String getNamaPelanggan() {
        return pelanggan != null ? pelanggan.getNama() : "-";
    }

    public String getNamaUser() {
        return user != null ? user.getUsername() : "-";
    }

    public String getStatusLabel() {
        return status != null ? status.getLabel() : "-";
    }

    @Override
    public String toString() {
        return "Transaksi{no='" + noTransaksi + "', pelanggan='" + getNamaPelanggan() + "', total=" + totalHarga + "}";
    }
}