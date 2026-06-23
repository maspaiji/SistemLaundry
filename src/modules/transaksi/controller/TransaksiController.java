package controller;

import app.MainApp;
import dao.LayananDAO;
import dao.PelangganDAO;
import dao.TransaksiDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import model.*;
import util.NotaGenerator;
import util.SessionManager;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class TransaksiController implements Initializable {

  // ── Header ────────────────────────────────────────────────
  @FXML
  private Label lblNoTransaksi;
  @FXML
  private Label lblUserLogin;
  @FXML
  private TextField txtCariTransaksi;

  // ── Pelanggan ─────────────────────────────────────────────
  @FXML
  private TextField txtCariPelanggan;
  @FXML
  private ListView<Pelanggan> listAutocomplete;
  @FXML
  private VBox boxPelangganDipilih;
  @FXML
  private Label lblNamaPelanggan;
  @FXML
  private Label lblHpPelanggan;
  @FXML
  private Label lblAlamatPelanggan;

  // ── Layanan ───────────────────────────────────────────────
  @FXML
  private ComboBox<Layanan> cboLayanan;
  @FXML
  private TextField txtBerat;
  @FXML
  private VBox boxDaftarLayanan;
  @FXML
  private Label lblJumlahLayanan;
  @FXML
  private TableView<DetailTransaksi> tblDetail;
  @FXML
  private TableColumn<DetailTransaksi, String> colNamaLayanan;
  @FXML
  private TableColumn<DetailTransaksi, String> colHargaPerKg;
  @FXML
  private TableColumn<DetailTransaksi, String> colBerat;
  @FXML
  private TableColumn<DetailTransaksi, String> colSubtotal;
  @FXML
  private TableColumn<DetailTransaksi, String> colEstimasiDetail;
  @FXML
  private TableColumn<DetailTransaksi, Void> colAksi;
  @FXML
  private TextArea txtCatatan;
  @FXML
  private DatePicker dpTglMasuk;

  // ── Pembayaran ────────────────────────────────────────────
  @FXML
  private Label lblSubtotalLayanan;
  @FXML
  private TextField txtBayar;
  @FXML
  private Label lblKembalian;

  // ── Statistik ─────────────────────────────────────────────
  @FXML
  private Label lblStatHariIni;
  @FXML
  private Label lblStatProses;
  @FXML
  private Label lblStatSelesai;

  // ── Tabel Transaksi Terkini ───────────────────────────────
  @FXML
  private TableView<RowTerkini> tblTransaksiTerkini;
  @FXML
  private TableColumn<RowTerkini, String> colTrxId;
  @FXML
  private TableColumn<RowTerkini, String> colTrxPelanggan;
  @FXML
  private TableColumn<RowTerkini, String> colTrxLayanan;
  @FXML
  private TableColumn<RowTerkini, String> colTrxBerat;
  @FXML
  private TableColumn<RowTerkini, String> colTrxSubtotal;
  @FXML
  private TableColumn<RowTerkini, String> colTrxEstimasi;
  @FXML
  private TableColumn<RowTerkini, String> colTrxStatus;
  @FXML
  private TableColumn<RowTerkini, Void> colTrxAksi;
  @FXML
  private ComboBox<String> cboFilterStatus;
  @FXML
  private Label lblJumlahTransaksi;

  // ── DAO & Data ────────────────────────────────────────────
  private final TransaksiDAO transaksiDAO = new TransaksiDAO();
  private final PelangganDAO pelangganDAO = new PelangganDAO();
  private final LayananDAO layananDAO = new LayananDAO();

  private final ObservableList<DetailTransaksi> listDetail = FXCollections.observableArrayList();
  private Pelanggan pelangganDipilih = null;

  private final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

  // ══════════════════════════════════════════════════════════
  @Override
  public void initialize(URL url, ResourceBundle rb) {
    setupNoTransaksi();
    setupUserLogin();
    setupTanggal();
    setupAutocomplete();
    setupTabelDetail();
    setupLayananCombo();
    pasangValidasiAngka(txtBerat, true);
    pasangValidasiAngka(txtBayar, true);
    setupTabelTerkini();
    setupKolomAksiTerkini(); // dipisah dari setupTabelTerkini
    setupFilterStatus();
    loadStatistik();
    loadTransaksiTerkini();
  }

  // ── Setup awal ────────────────────────────────────────────

  private void setupNoTransaksi() {
    lblNoTransaksi.setText(transaksiDAO.generateNoTransaksi());
  }

  private void setupUserLogin() {
    if (lblUserLogin != null && SessionManager.getUserLogin() != null) {
      lblUserLogin.setText("👤 " + SessionManager.getUserLogin().getUsername());
    }
  }

  private void setupTanggal() {
    dpTglMasuk.setValue(LocalDate.now());
  }

  // ── Statistik ─────────────────────────────────────────────

  private void loadStatistik() {
    List<Transaksi> semua = transaksiDAO.getAll();
    int jmlHariIni = 0, jmlProses = 0, jmlSelesai = 0;

    for (Transaksi t : semua) {
      if (t.getTglMasuk() != null && t.getTglMasuk().isEqual(LocalDate.now()))
        jmlHariIni++;

      switch (t.getStatus()) {
        case MASUK, DIPROSES, DICUCI, DISETRIKA -> jmlProses++;
        case SELESAI -> jmlSelesai++;
        default -> {
        }
      }
    }

    lblStatHariIni.setText(String.valueOf(jmlHariIni));
    lblStatProses.setText(String.valueOf(jmlProses));
    lblStatSelesai.setText(String.valueOf(jmlSelesai));
  }

  // ── Filter & Tabel Transaksi Terkini ─────────────────────

  private void setupFilterStatus() {
    cboFilterStatus.setItems(FXCollections.observableArrayList("Semua Status", "Masuk", "Diproses", "Dicuci",
        "Disetrika", "Selesai"));
    cboFilterStatus.setValue("Semua Status");
    cboFilterStatus.setOnAction(e -> loadTransaksiTerkini());
  }

  private void setupTabelTerkini() {
    colTrxId.setCellValueFactory(
        d -> new javafx.beans.property.SimpleStringProperty("#" + d.getValue().getNoTransaksi()));

    // Kolom pelanggan: nama (tebal) + no. HP (kecil)
    colTrxPelanggan.setCellFactory(col -> new TableCell<>() {
      @Override
      protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || getTableRow().getItem() == null) {
          setGraphic(null);
          return;
        }
        RowTerkini row = (RowTerkini) getTableRow().getItem();
        Label nama = new Label(row.getNamaPelanggan());
        nama.setStyle("-fx-font-weight:bold; -fx-font-size:13px; -fx-text-fill:#1E293B;");
        String hp = row.getTransaksi().getPelanggan() != null ? row.getTransaksi().getPelanggan().getNoHp()
            : "";
        Label lblHp = new Label(hp);
        lblHp.setStyle("-fx-font-size:11px; -fx-text-fill:#94A3B8;");
        setGraphic(new VBox(2, nama, lblHp));
        setText(null);
      }
    });

    colTrxLayanan.setCellValueFactory(
        d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getNamaLayanan()));
    colTrxBerat.setCellValueFactory(
        d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getBeratKg() + " Kg"));
    colTrxSubtotal.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
        "Rp " + NotaGenerator.rupiah(d.getValue().getSubtotal())));
    colTrxEstimasi.setCellValueFactory(d -> {
      LocalDate tgl = d.getValue().getTglSelesaiDetail();
      return new javafx.beans.property.SimpleStringProperty(tgl != null ? tgl.format(fmt) : "-");
    });

    // Kolom status: badge warna sesuai StatusTransaksi
    colTrxStatus.setCellFactory(col -> new TableCell<>() {
      @Override
      protected void updateItem(String item, boolean empty) {
        super.updateItem(item, empty);
        if (empty || getTableRow().getItem() == null) {
          setGraphic(null);
          return;
        }
        StatusTransaksi status = ((RowTerkini) getTableRow().getItem()).getStatusDetail();
        Label badge = new Label(status.getLabel());
        setGraphic(badge);
        setText(null);
      }
    });
  }

  /**
   * Setup kolom aksi (▶ 🖨 ✕ 🗑) dipisah dari setupTabelTerkini() agar setiap
   * method punya satu tanggung jawab yang jelas.
   */
  private void setupKolomAksiTerkini() {
    colTrxAksi.setCellFactory(col -> new TableCell<>() {

      private final Button btnNext = new Button("▶");
      private final Button btnNota = new Button("🖨");
      private final Button btnBatal = new Button("✕");
      private final Button btnHapus = new Button("🗑");
      private final HBox box = new HBox(6, btnNext, btnNota, btnBatal, btnHapus);

      {
        box.setAlignment(Pos.CENTER);

        // Terapkan style semua tombol sekaligus dengan loop
        Button[] tombol = { btnNext, btnNota, btnBatal, btnHapus };
        String[][] styleData = { { "#EFF6FF", "#2563EB" }, { "#F0FDF4", "#16A34A" }, { "#FFF7ED", "#EA580C" },
            { "#FEF2F2", "#DC2626" } };
        for (int i = 0; i < tombol.length; i++) {
          styleAksiBtn(tombol[i], styleData[i][0], styleData[i][1]);
        }

        // ▶ Update status detail ke tahap berikutnya
        btnNext.setOnAction(e -> {
          RowTerkini row = getTableView().getItems().get(getIndex());
          StatusTransaksi statusBaru = row.getStatusDetail().getNext();
          if (statusBaru == null)
            return;

          konfirmasiDanJalankan("Update Status", row.getNamaPelanggan() + " — " + row.getNamaLayanan() + "\n"
              + row.getStatusDetail().getLabel() + "  →  " + statusBaru.getLabel(), () -> {
                if (transaksiDAO.updateStatusDetail(row.getIdDetail(), statusBaru)) {
                  transaksiDAO.cekDanUpdateStatusInduk(row.getIdTransaksi());
                }
              });
        });

        // 🖨 Cetak nota transaksi
        btnNota.setOnAction(e -> {
          RowTerkini row = getTableView().getItems().get(getIndex());
          Transaksi t = row.getTransaksi();
          t.setDetails(transaksiDAO.getDetailByTransaksiId(t.getId()));
          tampilkanNota(t);
        });

        // ✕ Batalkan transaksi
        btnBatal.setOnAction(e -> {
          RowTerkini row = getTableView().getItems().get(getIndex());
          handleBatalkanTerkini(row.getTransaksi());
        });

        // 🗑 Hapus transaksi (Admin saja)
        btnHapus.setOnAction(e -> {
          RowTerkini row = getTableView().getItems().get(getIndex());
          handleHapusTerkini(row.getTransaksi());
        });
      }

      @Override
      protected void updateItem(Void v, boolean empty) {
        super.updateItem(v, empty);
        if (empty) {
          setGraphic(null);
          return;
        }

        RowTerkini row = getTableView().getItems().get(getIndex());
        btnNext.setDisable(row.getStatusDetail().isFinal());
        btnBatal.setDisable(row.getTransaksi().getStatus().isFinal());
        btnHapus.setVisible(SessionManager.isAdmin());
        btnHapus.setManaged(SessionManager.isAdmin());

        setGraphic(box);
        setText(null);
      }
    });
  }

  private void loadTransaksiTerkini() {
    String filterVal = cboFilterStatus.getValue();
    ObservableList<RowTerkini> baris = FXCollections.observableArrayList();

    for (Transaksi t : transaksiDAO.getAll()) {
      if (t.getStatus() == StatusTransaksi.DIAMBIL || t.getStatus() == StatusTransaksi.DIBATALKAN)
        continue;

      for (DetailTransaksi d : transaksiDAO.getDetailByTransaksiId(t.getId())) {
        if (filterVal != null && !filterVal.equals("Semua Status")
            && !d.getStatus().getLabel().equalsIgnoreCase(filterVal))
          continue;
        baris.add(new RowTerkini(t, d));
      }
    }

    tblTransaksiTerkini.setItems(baris);
    lblJumlahTransaksi.setText("Menampilkan " + baris.size() + " layanan");
  }

  // ── Handler Batalkan & Hapus (menggunakan helper bersama) ─

  private void handleBatalkanTerkini(Transaksi t) {
    konfirmasiDanJalankan(
        "Batalkan Transaksi", "Batalkan transaksi " + t.getNoTransaksi() + " (" + t.getNamaPelanggan() + ")?\n"
            + "Total: Rp " + NotaGenerator.rupiah(t.getTotalHarga()),
        () -> transaksiDAO.batalkan(t.getId()));
  }

  private void handleHapusTerkini(Transaksi t) {
    if (!SessionManager.isAdmin()) {
      showAlert(Alert.AlertType.WARNING, "Akses Ditolak", "Hanya Admin yang dapat menghapus transaksi.");
      return;
    }
    konfirmasiDanJalankan("Hapus Transaksi",
        "Hapus permanen transaksi " + t.getNoTransaksi() + "?\n⚠ Data tidak bisa dikembalikan!",
        () -> transaksiDAO.hapus(t.getId()));
  }

  // ── Cari Transaksi ────────────────────────────────────────

  @FXML
  private void handleCariTransaksi() {
    String keyword = txtCariTransaksi.getText().trim();
    if (keyword.isEmpty()) {
      loadTransaksiTerkini();
      return;
    }

    ObservableList<RowTerkini> baris = FXCollections.observableArrayList();
    for (Transaksi t : transaksiDAO.cari(keyword)) {
      if (t.getStatus() == StatusTransaksi.DIAMBIL || t.getStatus() == StatusTransaksi.DIBATALKAN)
        continue;
      for (DetailTransaksi d : transaksiDAO.getDetailByTransaksiId(t.getId())) {
        baris.add(new RowTerkini(t, d));
      }
    }
    tblTransaksiTerkini.setItems(baris);
    lblJumlahTransaksi.setText("Ditemukan " + baris.size() + " layanan");
  }

  // ── Autocomplete Pelanggan ────────────────────────────────

  private void setupAutocomplete() {
    listAutocomplete.setPrefHeight(0);
    listAutocomplete.setVisible(false);
    listAutocomplete.setManaged(false);

    txtCariPelanggan.textProperty().addListener((obs, lama, baru) -> cariPelangganRealtime(baru));
    listAutocomplete.setOnMouseClicked(e -> {
      Pelanggan dipilih = listAutocomplete.getSelectionModel().getSelectedItem();
      if (dipilih != null)
        pilihPelanggan(dipilih);
    });
  }

  private void cariPelangganRealtime(String keyword) {
    if (keyword == null || keyword.trim().length() < 2) {
      sembunyikanAutocomplete();
      return;
    }

    List<Pelanggan> hasil = pelangganDAO.cari(keyword.trim());
    if (hasil.isEmpty()) {
      sembunyikanAutocomplete();
      return;
    }

    listAutocomplete.setItems(FXCollections.observableArrayList(hasil));
    listAutocomplete.setPrefHeight(Math.min(hasil.size(), 4) * 36.0);
    listAutocomplete.setVisible(true);
    listAutocomplete.setManaged(true);
  }

  private void sembunyikanAutocomplete() {
    listAutocomplete.setPrefHeight(0);
    listAutocomplete.setVisible(false);
    listAutocomplete.setManaged(false);
  }

  private void pilihPelanggan(Pelanggan p) {
    pelangganDipilih = p;
    lblNamaPelanggan.setText(p.getNama());
    lblHpPelanggan.setText("📱 " + p.getNoHp());
    lblAlamatPelanggan.setText("📍 " + (p.getAlamat() != null && !p.getAlamat().isEmpty() ? p.getAlamat() : "-"));
    boxPelangganDipilih.setVisible(true);
    boxPelangganDipilih.setManaged(true);
    txtCariPelanggan.clear();
    sembunyikanAutocomplete();
  }

  // ── Layanan & Tabel Detail ────────────────────────────────

  private void setupLayananCombo() {
    cboLayanan.setItems(FXCollections.observableArrayList(layananDAO.getAll()));
  }

  private void setupTabelDetail() {
    colNamaLayanan.setCellValueFactory(
        d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getNamaLayanan()));
    colBerat.setCellValueFactory(
        d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getBeratKg() + " kg"));
    colHargaPerKg.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
        "Rp " + NotaGenerator.rupiah(d.getValue().getHargaPerKg())));
    colSubtotal.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(
        "Rp " + NotaGenerator.rupiah(d.getValue().getSubtotal())));

    colEstimasiDetail.setCellValueFactory(d -> {
      DetailTransaksi det = d.getValue();
      String est = "-";
      if (det.getTglSelesai() != null) {
        est = det.getTglSelesai().format(fmt);
      } else if (det.getLayanan() != null) {
        LocalDate tglM = dpTglMasuk.getValue() != null ? dpTglMasuk.getValue() : LocalDate.now();
        est = tglM.plusDays(det.getLayanan().getEstimasiHari()).format(fmt);
      }
      return new javafx.beans.property.SimpleStringProperty(est);
    });

    // Tombol hapus per baris detail
    colAksi.setCellFactory(col -> new TableCell<>() {
      private final Button btn = new Button("✕");
      {
        btn.setStyle("-fx-background-color:#FEE2E2; -fx-text-fill:#DC2626;"
            + "-fx-background-radius:4; -fx-padding:3 6; -fx-cursor:hand;");
        btn.setOnAction(e -> {
          listDetail.remove(getTableView().getItems().get(getIndex()));
          updateTampilan();
          if (listDetail.isEmpty()) {
            boxDaftarLayanan.setVisible(false);
            boxDaftarLayanan.setManaged(false);
          }
        });
      }

      @Override
      protected void updateItem(Void v, boolean empty) {
        super.updateItem(v, empty);
        setGraphic(empty ? null : btn);
      }
    });

    tblDetail.setItems(listDetail);
  }

  // ── Handler Tombol ────────────────────────────────────────

  @FXML
  private void handlePelangganBaru() {
    Dialog<Pelanggan> dialog = new Dialog<>();
    dialog.setTitle("Tambah Pelanggan Baru");
    dialog.setHeaderText(null);

    ButtonType btnSimpanType = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
    dialog.getDialogPane().getButtonTypes().addAll(btnSimpanType, ButtonType.CANCEL);

    TextField tfNama = new TextField();
    tfNama.setPromptText("Nama lengkap");
    TextField tfHp = new TextField();
    tfHp.setPromptText("Contoh: 081234567890");
    TextField tfAlamat = new TextField();
    tfAlamat.setPromptText("Alamat (opsional)");

    javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();
    grid.setHgap(12);
    grid.setVgap(10);
    grid.setPadding(new Insets(16));
    grid.addRow(0, new Label("Nama *"), tfNama);
    grid.addRow(1, new Label("No. HP *"), tfHp);
    grid.addRow(2, new Label("Alamat"), tfAlamat);
    dialog.getDialogPane().setContent(grid);
    tfNama.requestFocus();

    dialog.setResultConverter(btn -> {
      if (btn != btnSimpanType)
        return null;
      if (tfNama.getText().trim().isEmpty() || tfHp.getText().trim().isEmpty()) {
        showAlert(Alert.AlertType.WARNING, "Peringatan", "Nama dan No. HP wajib diisi!");
        return null;
      }
      Pelanggan baru = new Pelanggan(tfNama.getText().trim(), tfHp.getText().trim(), tfAlamat.getText().trim());
      int id = pelangganDAO.simpan(baru);
      if (id > 0) {
        baru.setId(id);
        return baru;
      }
      return null;
    });

    dialog.showAndWait().ifPresent(p -> {
      pilihPelanggan(p);
      showAlert(Alert.AlertType.INFORMATION, "Berhasil", "Pelanggan baru ditambahkan!");
    });
  }

  @FXML
  private void handleTambahLayanan() {
    Layanan layanan = cboLayanan.getValue();
    String beratStr = txtBerat.getText().trim();

    if (layanan == null) {
      showAlert(Alert.AlertType.WARNING, "Peringatan", "Pilih jenis layanan terlebih dahulu!");
      return;
    }
    if (beratStr.isEmpty()) {
      showAlert(Alert.AlertType.WARNING, "Peringatan", "Masukkan berat cucian!");
      return;
    }

    double berat;
    try {
      berat = Double.parseDouble(beratStr);
      if (berat <= 0)
        throw new NumberFormatException();
    } catch (NumberFormatException e) {
      showAlert(Alert.AlertType.WARNING, "Peringatan", "Berat harus berupa angka positif!");
      return;
    }

    DetailTransaksi detail = new DetailTransaksi(layanan, berat);
    LocalDate tglMasuk = dpTglMasuk.getValue() != null ? dpTglMasuk.getValue() : LocalDate.now();
    detail.setTglSelesai(tglMasuk.plusDays(layanan.getEstimasiHari()));

    listDetail.add(detail);
    boxDaftarLayanan.setVisible(true);
    boxDaftarLayanan.setManaged(true);
    updateTampilan();

    cboLayanan.setValue(null);
    txtBerat.clear();
    cboLayanan.requestFocus();
  }

  @FXML
  private void handleSimpan() {
    if (pelangganDipilih == null) {
      showAlert(Alert.AlertType.WARNING, "Belum Pilih Pelanggan", "Silakan pilih pelanggan terlebih dahulu.");
      return;
    }
    if (listDetail.isEmpty()) {
      showAlert(Alert.AlertType.WARNING, "Layanan Kosong", "Tambahkan minimal satu layanan.");
      return;
    }
    if (txtBayar.getText().trim().isEmpty()) {
      showAlert(Alert.AlertType.WARNING, "Pembayaran Kosong", "Masukkan nominal pembayaran.");
      return;
    }

    double bayar = Double.parseDouble(txtBayar.getText().trim());
    User userLogin = SessionManager.getUserLogin() != null ? SessionManager.getUserLogin()
        : new Kasir(1, "kasir1", "", true);

    Transaksi transaksi = new Transaksi(pelangganDipilih, userLogin);
    transaksi.setNoTransaksi(lblNoTransaksi.getText());
    transaksi.setTglMasuk(dpTglMasuk.getValue());
    transaksi.setDetails(new ArrayList<>(listDetail));
    transaksi.hitungTotal();
    transaksi.hitungEstimasiSelesai();
    transaksi.hitungKembalian(bayar);
    transaksi.setCatatan(txtCatatan.getText().trim());

    if (!transaksi.isPembayaranCukup()) {
      showAlert(Alert.AlertType.WARNING, "Pembayaran Kurang",
          "Nominal bayar kurang dari total!\nTotal: Rp " + NotaGenerator.rupiah(transaksi.getTotalHarga()));
      return;
    }

    int id = transaksiDAO.simpan(transaksi);
    if (id > 0) {
      transaksi.setDetails(new ArrayList<>(listDetail));
      tampilkanNota(transaksi);
      handleReset();
      setupNoTransaksi();
      loadStatistik();
      loadTransaksiTerkini();
    } else {
      showAlert(Alert.AlertType.ERROR, "Gagal", "Transaksi gagal disimpan.");
    }
  }

  @FXML
  private void handleReset() {
    listDetail.clear();
    pelangganDipilih = null;
    txtCariPelanggan.clear();
    txtBerat.clear();
    txtBayar.clear();
    txtCatatan.clear();
    cboLayanan.setValue(null);
    lblSubtotalLayanan.setText("Rp 0");
    lblKembalian.setText("Rp 0");
    lblKembalian.setStyle("-fx-font-size:12px; -fx-font-weight:bold; -fx-text-fill:#16A34A;");
    dpTglMasuk.setValue(LocalDate.now());
    boxPelangganDipilih.setVisible(false);
    boxPelangganDipilih.setManaged(false);
    boxDaftarLayanan.setVisible(false);
    boxDaftarLayanan.setManaged(false);
    lblJumlahLayanan.setText("0 layanan");
    sembunyikanAutocomplete();
  }

  @FXML
  private void handleRiwayat() {
    MainApp.navigateTo("src/resources/fxml/RiwayatTransaksi.fxml");
  }

  // ── Helper Kalkulasi ──────────────────────────────────────

  /**
   * Update semua tampilan kalkulasi sekaligus: total, jumlah layanan, dan
   * kembalian. Sebelumnya ini dua method terpisah.
   */
  private void updateTampilan() {
    double total = listDetail.stream().mapToDouble(DetailTransaksi::getSubtotal).sum();
    lblSubtotalLayanan.setText("Rp " + NotaGenerator.rupiah(total));
    lblJumlahLayanan.setText(listDetail.size() + " layanan");
    tblDetail.refresh();

    // Hitung kembalian sekaligus di sini
    try {
      String bayarStr = txtBayar.getText().trim();
      double bayar = bayarStr.isEmpty() ? 0 : Double.parseDouble(bayarStr);
      double kembalian = bayar - total;
      lblKembalian.setText("Rp " + NotaGenerator.rupiah(kembalian));
      lblKembalian.setStyle("-fx-font-size:12px; -fx-font-weight:bold;"
          + (kembalian < 0 ? "-fx-text-fill:#DC2626;" : "-fx-text-fill:#16A34A;"));
    } catch (NumberFormatException ignored) {
    }
  }

  // ── Nota Popup ────────────────────────────────────────────

  private void tampilkanNota(Transaksi t) {
    String isiNota = NotaGenerator.generate(t);

    TextArea area = new TextArea(isiNota);
    area.setEditable(false);
    area.setFont(Font.font("Courier New", 13));
    area.setPrefSize(400, 460);
    area.setStyle("-fx-background-color:white;");

    Button btnSimpan = new Button("💾 Simpan File");
    btnSimpan.setStyle("-fx-background-color:#2563EB; -fx-text-fill:white;"
        + "-fx-background-radius:8; -fx-padding:9 18; -fx-font-size:12px; -fx-cursor:hand;");
    btnSimpan.setOnAction(e -> simpanNotaKeFile(t, isiNota));

    Button btnTutup = new Button("Tutup");
    btnTutup.setStyle(
        "-fx-background-color:white; -fx-text-fill:#64748B;" + "-fx-border-color:#E2E8F0; -fx-border-radius:8;"
            + "-fx-background-radius:8; -fx-padding:9 18; -fx-font-size:12px; -fx-cursor:hand;");

    HBox tombol = new HBox(10, btnSimpan, btnTutup);
    tombol.setAlignment(Pos.CENTER);
    tombol.setPadding(new Insets(10));
    tombol.setStyle("-fx-background-color:#F8FAFC;");

    Stage popup = new Stage();
    popup.setTitle("Nota — " + t.getNoTransaksi());
    popup.setScene(new Scene(new VBox(area, tombol)));
    popup.setResizable(false);
    btnTutup.setOnAction(e -> popup.close());
    popup.show();
  }

  private void simpanNotaKeFile(Transaksi t, String isiNota) {
    try {
      java.io.File folder = new java.io.File("nota");
      if (!folder.exists())
        folder.mkdirs();
      String path = "nota/" + t.getNoTransaksi() + ".txt";
      java.io.FileWriter fw = new java.io.FileWriter(path);
      fw.write(isiNota);
      fw.close();
      showAlert(Alert.AlertType.INFORMATION, "Tersimpan!", "Nota disimpan di:\n" + path);
    } catch (Exception e) {
      showAlert(Alert.AlertType.ERROR, "Gagal", "Gagal simpan: " + e.getMessage());
    }
  }

  // ── Helper Umum ───────────────────────────────────────────

  /**
   * Helper bersama untuk dialog konfirmasi + aksi + reload. Menggantikan pola
   * try-catch + Alert yang berulang di handleBatalkan & handleHapus.
   *
   * @param judul Judul dialog
   * @param pesan Isi pesan konfirmasi
   * @param aksi  Aksi yang dijalankan jika pengguna klik OK
   */
  private void konfirmasiDanJalankan(String judul, String pesan, Runnable aksi) {
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle(judul);
    alert.setHeaderText(null);
    alert.setContentText(pesan);
    alert.showAndWait().ifPresent(btn -> {
      if (btn == ButtonType.OK) {
        aksi.run();
        loadStatistik();
        loadTransaksiTerkini();
      }
    });
  }

  /**
   * Validasi input agar hanya angka yang bisa diketik. bolehDesimal = true →
   * angka dengan titik diperbolehkan (misal berat, bayar)
   */
  private void pasangValidasiAngka(TextField kolomInput, boolean bolehDesimal) {
    kolomInput.addEventFilter(KeyEvent.KEY_TYPED, event -> {
      String aturan = bolehDesimal ? "[0-9.]" : "[0-9]";
      if (!event.getCharacter().matches(aturan))
        event.consume();
    });
  }

  private void styleAksiBtn(Button btn, String bg, String fg) {
    btn.setStyle("-fx-background-color:" + bg + "; -fx-text-fill:" + fg + ";"
        + "-fx-background-radius:6; -fx-font-size:11px; -fx-cursor:hand; -fx-padding:4 8;");
  }

  private void showAlert(Alert.AlertType type, String title, String msg) {
    Alert alert = new Alert(type);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(msg);
    alert.showAndWait();
  }
}