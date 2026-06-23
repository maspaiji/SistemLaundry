package modules.layanan.model;

public class PaketLaundry {
    private int idPaket;
    private String namaPaket;
    private String jenisPaket;
    private double harga;
    private int estimasiHari;
    private String deskripsi;

    public PaketLaundry(int idPaket, String namaPaket, String jenisPaket, double harga, int estimasiHari, String deskripsi) {
        this.idPaket = idPaket;
        this.namaPaket = namaPaket;
        this.jenisPaket = jenisPaket;
        this.harga = harga;
        this.estimasiHari = estimasiHari;
        this.deskripsi = deskripsi;
    }

    // Getter dan Setter
    public int getIdPaket() { return idPaket; }
    public void setIdPaket(int idPaket) { this.idPaket = idPaket; }
    
    public String getNamaPaket() { return namaPaket; }
    public void setNamaPaket(String namaPaket) { this.namaPaket = namaPaket; }
    
    public String getJenisPaket() { return jenisPaket; }
    public void setJenisPaket(String jenisPaket) { this.jenisPaket = jenisPaket; }
    
    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = harga; }
    
    public int getEstimasiHari() { return estimasiHari; }
    public void setEstimasiHari(int estimasiHari) { this.estimasiHari = estimasiHari; }
    
    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
}