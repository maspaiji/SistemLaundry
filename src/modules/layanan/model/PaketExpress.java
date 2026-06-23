package modules.layanan.model;

public class PaketExpress extends PaketLaundry {
    private String statusPrioritas;

    public PaketExpress(int idPaket, String namaPaket, String jenisPaket, double harga, int estimasiHari, String deskripsi, String statusPrioritas) {
        super(idPaket, namaPaket, jenisPaket, harga, estimasiHari, deskripsi);
        this.statusPrioritas = statusPrioritas;
    }

    public String getStatusPrioritas() { 
        return statusPrioritas; 
    }
}