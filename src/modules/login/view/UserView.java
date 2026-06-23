package modules.login.view;

import javafx.collections.FXCollections;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import modules.login.model.User;

public class UserView extends HBox {

    // Deklarasi Komponen
    private TextField kolomNama, kolomUsername, kolomNoHp;
    private PasswordField kolomPassword;
    private ComboBox<String> comboRole;
    private TextArea kolomAlamat;
    private CheckBox centangAktif;
    private TableView<User> tabelUser;
    private Button btnSimpan, btnUbah, btnHapus, btnBersih;

    public UserView() {
        this.setSpacing(30);
        this.getStyleClass().add("main");

        this.getStylesheets().add(getClass().getResource("/modules/login/css/user.css").toExternalForm());

        // Bagian Kiri
        VBox boxKiri = new VBox(20);
        boxKiri.setPrefWidth(400);
        boxKiri.getStyleClass().add("card");

        // Judul Form
        VBox headerForm = new VBox(5);
        Label lblJudulForm = new Label("Form Data Karyawan");
        lblJudulForm.getStyleClass().add("judul");
        Label lblSubForm = new Label("Isi detail informasi untuk karyawan baru");
        lblSubForm.getStyleClass().add("subjudul");
        headerForm.getChildren().addAll(lblJudulForm, lblSubForm);

        // Form Input
        kolomNama = createField("Masukkan nama lengkap", "inputTeks");
        kolomUsername = createField("Gunakan untuk login", "inputTeks");
        kolomPassword = new PasswordField();
        kolomPassword.setPromptText("Masukkan kata sandi");
        kolomPassword.getStyleClass().add("inputTeks");

        comboRole = new ComboBox<>(FXCollections.observableArrayList("admin", "kasir"));
        comboRole.setPromptText("Pilih Jabatan");
        comboRole.getStyleClass().add("comboBox");

        kolomNoHp = createField("Contoh: 08123456789", "inputTeks");
        kolomAlamat = new TextArea();
        kolomAlamat.setPrefHeight(80);
        kolomAlamat.setMaxWidth(Double.MAX_VALUE);
        kolomAlamat.getStyleClass().add("inputAlamat");

        centangAktif = new CheckBox("Akun Aktif");
        centangAktif.setSelected(true);
        centangAktif.setStyle("-fx-font-size: 14px; -fx-text-fill: #0F172A;");

        // Tombol
        HBox boxTombol = new HBox(12);
        btnSimpan = createButton("Simpan", "btnSimpan");
        btnUbah = createButton("Ubah", "btnUbah");
        btnHapus = createButton("Hapus", "btnHapus");
        boxTombol.getChildren().addAll(btnSimpan, btnUbah, btnHapus);

        btnBersih = createButton("Bersihkan Formulir", "btnBersih");

        boxKiri.getChildren().addAll(
                headerForm, new Separator(),
                createLabel("Nama Lengkap"), kolomNama,
                createLabel("Username"), kolomUsername,
                createLabel("Password"), kolomPassword,
                createLabel("Jabatan"), comboRole,
                createLabel("Nomor HP"), kolomNoHp,
                createLabel("Alamat"), kolomAlamat,
                centangAktif, boxTombol, btnBersih);

        // Tabel User
        VBox boxKanan = new VBox(20);
        HBox.setHgrow(boxKanan, Priority.ALWAYS);
        boxKanan.getStyleClass().add("card");

        VBox headerTabel = new VBox(5);
        Label lblJudulTabel = new Label("Daftar Karyawan");
        lblJudulTabel.getStyleClass().add("judul");
        Label lblSubTabel = new Label("Klik pada baris tabel untuk mengubah atau menghapus data");
        lblSubTabel.getStyleClass().add("subjudul");
        headerTabel.getChildren().addAll(lblJudulTabel, lblSubTabel);

        tabelUser = new TableView<>();
        tabelUser.getStyleClass().add("tabel");
        tabelUser.setPlaceholder(new Label("Belum ada data karyawan"));
        VBox.setVgrow(tabelUser, Priority.ALWAYS);
        tabelUser.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        setupTableColumns();

        boxKanan.getChildren().addAll(headerTabel, new Separator(), tabelUser);
        this.getChildren().addAll(boxKiri, boxKanan);
    }

    private void setupTableColumns() {
        addColumn("ID", "id", 50, "CENTER");
        addColumn("Nama Lengkap", "nama", 200, "CENTER_LEFT");
        addColumn("Username", "username", 130, "CENTER_LEFT");
        addColumn("Jabatan", "role", 100, "CENTER");
        addColumn("No HP", "noHp", 150, "CENTER");
        addColumn("Status Aktif", "statusAktif", 110, "CENTER");
    }

    private void addColumn(String text, String property, double width, String align) {
        TableColumn<User, String> col = new TableColumn<>(text);
        col.setCellValueFactory(new PropertyValueFactory<>(property));
        col.setPrefWidth(width);
        col.setStyle("-fx-alignment: " + align + ";");
        tabelUser.getColumns().add(col);
    }

    private TextField createField(String prompt, String styleClass) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.getStyleClass().add(styleClass);
        tf.setMaxWidth(Double.MAX_VALUE);
        return tf;
    }

    private Label createLabel(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("labelInput");
        return l;
    }

    private Button createButton(String text, String styleClass) {
        Button btn = new Button(text);
        btn.getStyleClass().add(styleClass);
        HBox.setHgrow(btn, Priority.ALWAYS);
        btn.setMaxWidth(Double.MAX_VALUE);
        return btn;
    }

    // Getter untuk Controller
    public TextField getKolomNama() {
        return kolomNama;
    }

    public TextField getKolomUsername() {
        return kolomUsername;
    }

    public PasswordField getKolomPassword() {
        return kolomPassword;
    }

    public ComboBox<String> getComboRole() {
        return comboRole;
    }

    public TextField getKolomNoHp() {
        return kolomNoHp;
    }

    public TextArea getKolomAlamat() {
        return kolomAlamat;
    }

    public CheckBox getCentangAktif() {
        return centangAktif;
    }

    public TableView<User> getTabelUser() {
        return tabelUser;
    }

    public Button getBtnSimpan() {
        return btnSimpan;
    }

    public Button getBtnUbah() {
        return btnUbah;
    }

    public Button getBtnHapus() {
        return btnHapus;
    }

    public Button getBtnBersih() {
        return btnBersih;
    }
}