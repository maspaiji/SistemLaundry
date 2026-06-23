package modules.login.model;

public class Admin extends User {

    public Admin() {
        super();
        this.role = "admin";
    }

    public Admin(int id, String nama, String username, String password, String noHp, String alamat, boolean aktif) {
        super(id, nama, username, password, "admin", noHp, alamat, aktif);
    }

    @Override
    public boolean aksesLaporan() {
        return true;
    }

    @Override
    public boolean kelolaUser() {
        return true;
    }
}