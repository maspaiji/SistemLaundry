package modules.layanan.controller;

import modules.layanan.dao.PaketDao;
import modules.layanan.model.PaketLaundry;
import modules.layanan.model.PaketExpress;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import java.util.ArrayList;

public class LayananController {
    @FXML
    private TextField txtCari;
    @FXML
    private FlowPane cardContainer;

    private final PaketDao paketDao = new PaketDao();

    @FXML
    public void initialize() {
        // Hubungkan file CSS ke container utama
        try {
            cardContainer.getStylesheets().add(getClass().getResource("/modules/layanan/css/layanan.css").toExternalForm());
        } catch (Exception e) {
            System.out.println("Gagal memuat CSS, tapi aplikasi tetap jalan!");
        }

        refreshData();
        txtCari.setOnKeyReleased(e -> refreshData());
    }

    private void refreshData() {
        cardContainer.getChildren().clear();
        ArrayList<PaketLaundry> listPaket = paketDao.ambilSemuaPaket(txtCari.getText());

        for (PaketLaundry p : listPaket) {
            // Kotak Kartu
            VBox card = new VBox(10);
            card.setPadding(new Insets(20));
<<<<<<< HEAD
            card.setStyle("-fx-background-color: #ffffff; " +
                    "-fx-border-color: #e2e8f0; " +
                    "-fx-border-width: 1; " +
                    "-fx-border-radius: 16; " +
                    "-fx-background-radius: 16; " +
                    "-fx-pref-width: 280; " +
                    "-fx-min-width: 280; " +
                    "-fx-effect: dropshadow(three-pass-box, rgba(148, 163, 184, 0.12), 15, 0, 0, 8);");
=======
            card.setStyle("-fx-background-color: #ffffff; -fx-border-color: #e2e8f0; -fx-border-width: 1; -fx-border-radius: 16; -fx-background-radius: 16; -fx-pref-width: 280; -fx-min-width: 280; -fx-effect: dropshadow(three-pass-box, rgba(148, 163, 184, 0.12), 15, 0, 0, 8);");
>>>>>>> 8f2328f4f1711b2a1fdca287be6e2813b16bcab2

            // Badge Atas
            HBox topRow = new HBox();
            topRow.setAlignment(Pos.CENTER_RIGHT);
<<<<<<< HEAD

=======
>>>>>>> 8f2328f4f1711b2a1fdca287be6e2813b16bcab2
            Label lblBadge = new Label();
            if (p.getJenisPaket().equalsIgnoreCase("Express")) {
                PaketExpress exp = new PaketExpress(p.getIdPaket(), p.getNamaPaket(), p.getJenisPaket(), p.getHarga(),
                        p.getEstimasiHari(), p.getDeskripsi(), "POPULER");
                lblBadge.setText(exp.getStatusPrioritas());
                lblBadge.setStyle(
                        "-fx-background-color: #0d9488; -fx-text-fill: #ffffff; -fx-padding: 4 10; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 6;");
                topRow.getChildren().add(lblBadge);
            } else if (p.getJenisPaket().equalsIgnoreCase("Khusus")) {
                lblBadge.setText("KHUSUS");
                lblBadge.setStyle(
                        "-fx-background-color: #eff6ff; -fx-text-fill: #1d4ed8; -fx-padding: 4 10; -fx-font-size: 11px; -fx-font-weight: bold; -fx-background-radius: 6;");
                topRow.getChildren().add(lblBadge);
            }
            card.getChildren().add(topRow);

            // Nama Paket
            Label lblNama = new Label(p.getNamaPaket());
            lblNama.setStyle("-fx-font-weight: 800; -fx-font-size: 18px; -fx-text-fill: #1e293b;");
            card.getChildren().add(lblNama);
<<<<<<< HEAD

            // Deskripsi Paket
=======
            
            // Deskripsi
>>>>>>> 8f2328f4f1711b2a1fdca287be6e2813b16bcab2
            Label lblDesc = new Label(p.getDeskripsi());
            lblDesc.setWrapText(true);
            lblDesc.setMinHeight(50);
            lblDesc.setStyle("-fx-text-fill: #64748b; -fx-font-size: 13px; -fx-line-spacing: 3;");
            card.getChildren().add(lblDesc);

            // Satuan Harga
            String labelSatuan = p.getNamaPaket().toLowerCase().contains("bedcover") ? "Harga Per Pcs" : "Harga Per Kg";
            Label lblInfoSatuan = new Label(labelSatuan);
            lblInfoSatuan.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 11px; -fx-font-weight: bold;");
            card.getChildren().add(lblInfoSatuan);

            // Harga dan Waktu
            HBox infoRow = new HBox(10);
            infoRow.setAlignment(Pos.CENTER_LEFT);
<<<<<<< HEAD

=======
>>>>>>> 8f2328f4f1711b2a1fdca287be6e2813b16bcab2
            String hargaFormatted = "Rp " + String.format("%,.0f", p.getHarga()).replace(',', '.');
            Label lblHarga = new Label(hargaFormatted);
            lblHarga.setStyle("-fx-font-weight: 800; -fx-font-size: 20px; -fx-text-fill: #0f172a;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

<<<<<<< HEAD
            // Format teks durasi (Hari / Jam)
            String teksDurasi = p.getJenisPaket().equalsIgnoreCase("Express") ? p.getEstimasiHari() + " Jam"
                    : p.getEstimasiHari() + " Hari";
            Label lblWaktu = new Label("⏱ " + teksDurasi);
            lblWaktu.setStyle(
                    "-fx-background-color: #f1f5f9; -fx-text-fill: #475569; -fx-padding: 5 10; -fx-background-radius: 8; -fx-font-size: 12px; -fx-font-weight: bold;");

=======
            String teksDurasi = p.getJenisPaket().equalsIgnoreCase("Express") ? p.getEstimasiHari() + " Jam" : p.getEstimasiHari() + " Hari";
            Label lblWaktu = new Label("⏱ " + teksDurasi);
            lblWaktu.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #475569; -fx-padding: 5 10; -fx-background-radius: 8; -fx-font-size: 12px; -fx-font-weight: bold;");
>>>>>>> 8f2328f4f1711b2a1fdca287be6e2813b16bcab2
            infoRow.getChildren().addAll(lblHarga, spacer, lblWaktu);
            card.getChildren().add(infoRow);

            // Tombol Aksi (Bagian yang Kita Sesuaikan Sederhana)
            HBox aksiBox = new HBox(8);
            aksiBox.setPadding(new Insets(10, 0, 0, 0));

            Button btnEdit = new Button("Edit");
<<<<<<< HEAD
            btnEdit.setStyle(
                    "-fx-background-color: #f8fafc; -fx-text-fill: #64748b; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-background-radius: 6; -fx-cursor: hand;");
            btnEdit.setOnAction(e -> tampilkanFormDialog(p));

            Button btnHapus = new Button("Hapus");
            btnHapus.setStyle(
                    "-fx-background-color: #fff1f2; -fx-text-fill: #e11d48; -fx-background-radius: 6; -fx-cursor: hand; -fx-font-weight: bold;");
=======
            btnEdit.setStyle("-fx-background-color: #f8fafc; -fx-text-fill: #64748b; -fx-border-color: #cbd5e1; -fx-border-radius: 6; -fx-background-radius: 6; -fx-cursor: hand;");
            btnEdit.getStyleClass().add("btn-edit-hover"); // Tambah hover dari CSS
            btnEdit.setOnAction(e -> tampilkanFormDialog(p));

            Button btnHapus = new Button("Hapus");
            btnHapus.setStyle("-fx-background-color: #fff1f2; -fx-text-fill: #e11d48; -fx-background-radius: 6; -fx-cursor: hand; -fx-font-weight: bold;");
            btnHapus.getStyleClass().add("btn-hapus-hover"); // Tambah hover dari CSS
>>>>>>> 8f2328f4f1711b2a1fdca287be6e2813b16bcab2
            btnHapus.setOnAction(e -> {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Hapus paket " + p.getNamaPaket() + "?",
                        ButtonType.YES, ButtonType.NO);
                alert.showAndWait().ifPresent(response -> {
                    if (response == ButtonType.YES) {
                        paketDao.hapusPaket(p.getIdPaket());
                        refreshData();
                    }
                });
            });

            aksiBox.getChildren().addAll(btnEdit, btnHapus);
            card.getChildren().add(aksiBox);

            cardContainer.getChildren().add(card);
        }
    }

    @FXML public void handleTambahLayanan() { tampilkanFormDialog(null); }

    private void tampilkanFormDialog(PaketLaundry paketLama) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(paketLama == null ? "Tambah Paket Baru" : "Edit Paket");
        ButtonType simpanButtonType = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(simpanButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        TextField txtNama = new TextField();
        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Reguler", "Express", "Khusus");
        cbJenis.setValue("Reguler");
        TextField txtHarga = new TextField();
        TextField txtEstimasi = new TextField();
        TextArea txtDesc = new TextArea();
        txtDesc.setPrefRowCount(3);

        if (paketLama != null) {
            txtNama.setText(paketLama.getNamaPaket());
            cbJenis.setValue(paketLama.getJenisPaket());
            txtHarga.setText(String.valueOf((int) paketLama.getHarga()));
            txtEstimasi.setText(String.valueOf(paketLama.getEstimasiHari()));
            txtDesc.setText(paketLama.getDeskripsi());
        }

        grid.add(new Label("Nama Paket:"), 0, 0);
        grid.add(txtNama, 1, 0);
        grid.add(new Label("Jenis Paket:"), 0, 1);
        grid.add(cbJenis, 1, 1);
        grid.add(new Label("Harga (Rp):"), 0, 2);
        grid.add(txtHarga, 1, 2);
        grid.add(new Label("Estimasi Waktu:"), 0, 3);
        grid.add(txtEstimasi, 1, 3);
        grid.add(new Label("Deskripsi:"), 0, 4);
        grid.add(txtDesc, 1, 4);
        dialog.getDialogPane().setContent(grid);

        dialog.showAndWait().ifPresent(response -> {
            if (response == simpanButtonType) {
                if (!txtNama.getText().isEmpty() && !txtHarga.getText().isEmpty()) {
                    try {
                        String nama = txtNama.getText();
                        String jenis = cbJenis.getValue();
                        double harga = Double.parseDouble(txtHarga.getText());
                        int estimasi = Integer.parseInt(txtEstimasi.getText());
                        String deskripsi = txtDesc.getText();

                        if (paketLama == null) {
<<<<<<< HEAD
                            paketDao.tambahPaket(new PaketLaundry(0, nama, jenis, harga, estimasi, deskripsi)); // 5.
                                                                                                                // Diubah
                                                                                                                // ke
                                                                                                                // paketDao
                        } else {
                            paketDao.updatePaket(
                                    new PaketLaundry(paketLama.getIdPaket(), nama, jenis, harga, estimasi, deskripsi)); // 6.
                                                                                                                        // Diubah
                                                                                                                        // ke
                                                                                                                        // paketDao
=======
                            paketDao.tambahPaket(new PaketLaundry(0, nama, jenis, harga, estimasi, deskripsi));
                        } else {
                            paketDao.updatePaket(new PaketLaundry(paketLama.getIdPaket(), nama, jenis, harga, estimasi, deskripsi));
>>>>>>> 8f2328f4f1711b2a1fdca287be6e2813b16bcab2
                        }
                        refreshData();
                    } catch (NumberFormatException e) {
                        System.out.println("Error: Input harga atau estimasi waktu harus berupa angka!");
                    }
                }
            }
        });
    }
}