package modules.layanan.model;

public class Layanan {

    protected int idPaket;
    protected String namaPaket;
    protected double harga;

    public Layanan(int idPaket, String namaPaket, double harga) {
        this.idPaket = idPaket;
        this.namaPaket = namaPaket;
        this.harga = harga;
    }

    public int getIdPaket() {
        return idPaket;
    }

    public void setIdPaket(int idPaket) {
        this.idPaket = idPaket;
    }

    public String getNamaPaket() {
        return namaPaket;
    }

    public void setNamaPaket(String namaPaket) {
        this.namaPaket = namaPaket;
    }

    public double getHarga() {
        return harga;
    }

    public void setHarga(double harga) {
        this.harga = harga;
    }
}