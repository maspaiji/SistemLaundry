package modules.login.model;

public class Kasir extends User {

    public Kasir() {
        super();
        this.role = "kasir";
    }

    public Kasir(int id, String nama, String username, String password, String noHp, String alamat, boolean aktif) {
        super(id, nama, username, password, "kasir", noHp, alamat, aktif);
    }

    @Override
    public boolean aksesLaporan() {
        return false;
    }

    @Override
    public boolean kelolaUser() {
        return false;
    }
}