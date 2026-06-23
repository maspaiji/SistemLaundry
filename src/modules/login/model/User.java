package modules.login.model;

public class User {

    // 1. DAFTAR ATRIBUT
    protected int id;
    protected String nama;
    protected String username;
    protected String password;
    protected String role;
    protected String noHp;
    protected String alamat;
    protected boolean aktif;

    // 2. CONSTRUCTOR KOSONG
    public User() {
    }

    // 3. CONSTRUCTOR LENGKAP
    public User(int id, String nama, String username, String password, String role, String noHp, String alamat,
            boolean aktif) {
        this.id = id;
        this.nama = nama;
        this.username = username;
        this.password = password;
        this.role = role;
        this.noHp = noHp;
        this.alamat = alamat;
        this.aktif = aktif;
    }

    // 4. METHOD HAK AKSES
    public boolean aksesLaporan() {
        return false;
    }

    public boolean kelolaUser() {
        return false;
    }

    // 5. KUMPULAN GETTER DAN SETTER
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

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    // 6. FUNGSI KHUSUS UNTUK TAMPILAN TABEL JAVAFX
    public String getStatusAktif() {
        if (this.aktif == true) {
            return "Aktif";
        } else {
            return "Nonaktif";
        }
    }

    // 7. TOSTRING UNTUK DEBUGGING
    @Override
    public String toString() {
        return "User{" + "nama='" + nama + '\'' + ", role='" + role + '\'' + '}';
    }
}