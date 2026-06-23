package modules.login.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import modules.login.dao.UserDAO;
import modules.login.model.Admin;
import modules.login.model.Kasir;
import modules.login.model.User;
import modules.login.view.UserView;

import java.util.Optional;

public class UserController {

  private UserView view;
  private UserDAO daoUser = new UserDAO();
  private int idTerpilih = 0;

  // Constructor menerima view agar bisa berinteraksi dengan komponen UI
  public UserController(UserView view) {
    this.view = view;
    setupListeners();
    tampilkanDataKeTabel();
  }

  private void setupListeners() {
    view.getBtnSimpan().setOnAction(e -> tambahData());
    view.getBtnUbah().setOnAction(e -> ubahData());
    view.getBtnHapus().setOnAction(e -> hapusData());
    view.getBtnBersih().setOnAction(e -> bersihkanForm());
    view.getTabelUser().setOnMouseClicked(e -> pilihBarisTabel());
  }

  private void tampilkanDataKeTabel() {
    ObservableList<User> daftarUser = FXCollections.observableArrayList(daoUser.ambilSemuaUser());
    view.getTabelUser().setItems(daftarUser);
  }

  private void pilihBarisTabel() {
    User userDiklik = view.getTabelUser().getSelectionModel().getSelectedItem();

    if (userDiklik != null) {
      idTerpilih = userDiklik.getId();
      view.getKolomNama().setText(userDiklik.getNama());
      view.getKolomUsername().setText(userDiklik.getUsername());
      view.getKolomPassword().setText(userDiklik.getPassword());
      view.getComboRole().setValue(userDiklik.getRole());
      view.getKolomNoHp().setText(userDiklik.getNoHp());
      view.getKolomAlamat().setText(userDiklik.getAlamat());
      view.getCentangAktif().setSelected(userDiklik.isAktif());
    }
  }

  private void tambahData() {
    if (view.getKolomNama().getText().isEmpty() || view.getComboRole().getValue() == null) {
      munculkanPeringatan("Peringatan", "Nama dan Role wajib diisi!");
      return;
    }

    User userBaru;
    if (view.getComboRole().getValue().equals("admin")) {
      userBaru = new Admin(0, view.getKolomNama().getText(), view.getKolomUsername().getText(),
          view.getKolomPassword().getText(),
          view.getKolomNoHp().getText(), view.getKolomAlamat().getText(), view.getCentangAktif().isSelected());
    } else {
      userBaru = new Kasir(0, view.getKolomNama().getText(), view.getKolomUsername().getText(),
          view.getKolomPassword().getText(),
          view.getKolomNoHp().getText(), view.getKolomAlamat().getText(), view.getCentangAktif().isSelected());
    }

    if (daoUser.tambahUser(userBaru)) {
      munculkanInformasi("Sukses", "Data karyawan berhasil ditambahkan!");
      bersihkanForm();
      tampilkanDataKeTabel();
    } else {
      munculkanPeringatan("Gagal", "Terjadi kesalahan saat menyimpan ke database.");
    }
  }

  private void ubahData() {
    if (idTerpilih == 0) {
      munculkanPeringatan("Peringatan", "Pilih dulu data di tabel yang mau diubah!");
      return;
    }

    User userDiubah;
    if (view.getComboRole().getValue().equals("admin")) {
      userDiubah = new Admin(idTerpilih, view.getKolomNama().getText(), view.getKolomUsername().getText(),
          view.getKolomPassword().getText(),
          view.getKolomNoHp().getText(), view.getKolomAlamat().getText(), view.getCentangAktif().isSelected());
    } else {
      userDiubah = new Kasir(idTerpilih, view.getKolomNama().getText(), view.getKolomUsername().getText(),
          view.getKolomPassword().getText(),
          view.getKolomNoHp().getText(), view.getKolomAlamat().getText(), view.getCentangAktif().isSelected());
    }

    if (daoUser.ubahUser(userDiubah)) {
      munculkanInformasi("Sukses", "Data karyawan berhasil diperbarui!");
      bersihkanForm();
      tampilkanDataKeTabel();
    } else {
      munculkanPeringatan("Gagal", "Gagal memperbarui data.");
    }
  }

  private void hapusData() {
    if (idTerpilih == 0) {
      munculkanPeringatan("Peringatan", "Pilih dulu data di tabel yang mau dihapus!");
      return;
    }

    Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
    konfirmasi.setTitle("Konfirmasi Hapus");
    konfirmasi.setHeaderText(null);
    konfirmasi.setContentText("Yakin ingin menghapus karyawan " + view.getKolomNama().getText() + "?");

    Optional<ButtonType> pilihan = konfirmasi.showAndWait();
    if (pilihan.isPresent() && pilihan.get() == ButtonType.OK) {
      if (daoUser.hapusUser(idTerpilih)) {
        munculkanInformasi("Sukses", "Data berhasil dihapus!");
        bersihkanForm();
        tampilkanDataKeTabel();
      } else {
        munculkanPeringatan("Gagal", "Gagal menghapus data.");
      }
    }
  }

  private void bersihkanForm() {
    idTerpilih = 0;
    view.getKolomNama().clear();
    view.getKolomUsername().clear();
    view.getKolomPassword().clear();
    view.getComboRole().setValue(null);
    view.getKolomNoHp().clear();
    view.getKolomAlamat().clear();
    view.getCentangAktif().setSelected(true);
    view.getTabelUser().getSelectionModel().clearSelection();
  }

  private void munculkanPeringatan(String judul, String isiPesan) {
    Alert alert = new Alert(Alert.AlertType.WARNING);
    alert.setTitle(judul);
    alert.setHeaderText(null);
    alert.setContentText(isiPesan);
    alert.showAndWait();
  }

  private void munculkanInformasi(String judul, String isiPesan) {
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle(judul);
    alert.setHeaderText(null);
    alert.setContentText(isiPesan);
    alert.showAndWait();
  }
}