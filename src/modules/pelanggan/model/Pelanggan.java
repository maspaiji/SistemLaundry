package modules.pelanggan.model;

public class Pelanggan {
  private int id;
  private String nama;
  private String telepon;
  private String status;
  private String alamat;

  public Pelanggan() {
  }

  public Pelanggan(int id, String nama, String telepon, String status, String alamat) {
    this.id = id;
    this.nama = nama;
    this.telepon = telepon;
    this.status = status;
    this.alamat = alamat;
  }

  public int getId() {
    return id;
  }

  public void setId(int id) {
    this.id = id;
  }

  public String getNama() {
    return nama;
  }

  public void setNama(String nama) {
    this.nama = nama;
  }

  public String getTelepon() {
    return telepon;
  }

  public void setTelepon(String telepon) {
    this.telepon = telepon;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public String getAlamat() {
    return alamat;
  }

  public void setAlamat(String alamat) {
    this.alamat = alamat;
  }

  @Override
  public String toString() {
    return "Pelanggan{id=" + id + ", nama='" + nama + "', telepon='" + telepon + "', status='" + status + "', alamat='"
        + alamat + "'}";
  }
}
