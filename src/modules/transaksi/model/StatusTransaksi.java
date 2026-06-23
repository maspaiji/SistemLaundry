package model;

/**
 * Enum untuk status laundry. Urutan alur: MASUK → DIPROSES → DICUCI → DISETRIKA
 * → SELESAI → DIAMBIL Status khusus: DIBATALKAN (bisa dari status manapun,
 * khusus Admin)
 */
public enum StatusTransaksi {

  MASUK("Masuk"), DIPROSES("Diproses"), DICUCI("Dicuci"), DISETRIKA("Disetrika"), SELESAI("Selesai"),
  DIAMBIL("Diambil"), DIBATALKAN("Dibatalkan");

  private final String label; // label tampil di UI

  StatusTransaksi(String label) {
    this.label = label;
  }

  public String getLabel() {
    return label;
  }

  /**
   * Ambil status berikutnya dalam alur normal. Mengembalikan null jika sudah
   * DIAMBIL atau DIBATALKAN.
   */
  public StatusTransaksi getNext() {
    return switch (this) {
      case MASUK -> DIPROSES;
      case DIPROSES -> DICUCI;
      case DICUCI -> DISETRIKA;
      case DISETRIKA -> SELESAI;
      case SELESAI -> DIAMBIL;
      default -> null; // DIAMBIL & DIBATALKAN = final state
    };
  }

  /**
   * Cek apakah status ini masih bisa diupdate.
   */
  public boolean isFinal() {
    return this == DIAMBIL || this == DIBATALKAN;
  }

  /**
   * Parse dari string database ke enum.
   */
  public static StatusTransaksi fromString(String value) {
    for (StatusTransaksi s : values()) {
      if (s.name().equalsIgnoreCase(value) || s.label.equalsIgnoreCase(value)) {
        return s;
      }
    }
    return MASUK; // default fallback
  }

  @Override
  public String toString() {
    return label;
  }
}