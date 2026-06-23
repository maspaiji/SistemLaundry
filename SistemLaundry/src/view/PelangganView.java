package view;

import controller.PelangganController;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.control.ListCell;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;
import model.Pelanggan;

import java.util.List;
import java.util.Optional;

public class PelangganView {

    private PelangganController controller = new PelangganController();
    private TableView<Pelanggan> table;
    private ObservableList<Pelanggan> pelangganList = FXCollections.observableArrayList();
    private TextField searchField;
    private Label totalLabel;

    public VBox createView() {
        VBox root = new VBox(0);
        root.setStyle("-fx-background-color: #f1f5f9;");

        // ===== PAGE HEADER =====
        HBox pageHeader = createPageHeader();

        // ===== CONTENT =====
        VBox content = new VBox(16);
        content.setPadding(new Insets(24));

        // Toolbar: search + tambah
        HBox toolbar = createToolbar();

        // Table
        VBox tableCard = createTableCard();

        content.getChildren().addAll(toolbar, tableCard);
        root.getChildren().addAll(pageHeader, content);
        VBox.setVgrow(content, Priority.ALWAYS);

        // Load data
        loadData();

        return root;
    }

    private HBox createPageHeader() {
        HBox header = new HBox();
        header.setPadding(new Insets(20, 24, 20, 24));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle(
            "-fx-background-color: white;" +
            "-fx-border-color: #e2e8f0;" +
            "-fx-border-width: 0 0 1 0;"
        );

        VBox titleBox = new VBox(3);
        Label title = new Label("Pelanggan");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        Label subtitle = new Label("Kelola data pelanggan untuk sistem laundry Anda");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #64748b;");
        titleBox.getChildren().addAll(title, subtitle);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Stats badge
        HBox statsBadge = new HBox(8);
        statsBadge.setAlignment(Pos.CENTER);
        statsBadge.setPadding(new Insets(8, 16, 8, 16));
        statsBadge.setStyle(
            "-fx-background-color: #eff6ff;" +
            "-fx-background-radius: 10px;" +
            "-fx-border-color: #bfdbfe;" +
            "-fx-border-radius: 10px;" +
            "-fx-border-width: 1;"
        );
        Label statsIcon = new Label("👥");
        statsIcon.setStyle("-fx-font-size: 16px;");
        totalLabel = new Label("0 Pelanggan");
        totalLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #3b82f6;");
        statsBadge.getChildren().addAll(statsIcon, totalLabel);

        header.getChildren().addAll(titleBox, spacer, statsBadge);
        return header;
    }

    private HBox createToolbar() {
        HBox toolbar = new HBox(12);
        toolbar.setAlignment(Pos.CENTER_LEFT);

        // Search field
        HBox searchBox = new HBox(0);
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 8px;" +
            "-fx-border-color: #e2e8f0;" +
            "-fx-border-radius: 8px;" +
            "-fx-border-width: 1px;"
        );
        searchBox.setPrefHeight(40);

        Label searchIcon = new Label("🔍");
        searchIcon.setStyle("-fx-padding: 0 8 0 12; -fx-font-size: 14px;");

        searchField = new TextField();
        searchField.setPromptText("Cari nama, alamat, nomor telepon...");
        searchField.setPrefWidth(300);
        searchField.setPrefHeight(40);
        searchField.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-border-color: transparent;" +
            "-fx-font-size: 13px;" +
            "-fx-text-fill: #0f172a;"
        );
        searchBox.getChildren().addAll(searchIcon, searchField);

        // Search listener
        searchField.textProperty().addListener((obs, old, newVal) -> {
            if (newVal.trim().isEmpty()) {
                loadData();
            } else {
                searchData(newVal.trim());
            }
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Tambah button
        Button tambahBtn = new Button("+ Tambah Pelanggan");
        tambahBtn.setPrefHeight(40);
        tambahBtn.setPadding(new Insets(0, 18, 0, 18));
        tambahBtn.setStyle(
            "-fx-background-color: #3b82f6;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8px;" +
            "-fx-cursor: hand;"
        );
        tambahBtn.setOnMouseEntered(e -> tambahBtn.setStyle(
            "-fx-background-color: #2563eb;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8px;" +
            "-fx-cursor: hand;"
        ));
        tambahBtn.setOnMouseExited(e -> tambahBtn.setStyle(
            "-fx-background-color: #3b82f6;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8px;" +
            "-fx-cursor: hand;"
        ));
        tambahBtn.setOnAction(e -> showTambahDialog());

        toolbar.getChildren().addAll(searchBox, spacer, tambahBtn);
        return toolbar;
    }

    private VBox createTableCard() {
        VBox card = new VBox(0);
        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 14px;" +
            "-fx-border-color: #e2e8f0;" +
            "-fx-border-radius: 14px;" +
            "-fx-border-width: 1;"
        );

        DropShadow shadow = new DropShadow();
        shadow.setColor(Color.web("#00000012"));
        shadow.setRadius(12);
        shadow.setOffsetY(4);
        card.setEffect(shadow);

        // === Header di dalam tabel card ===
        HBox tableHeader = new HBox();
        tableHeader.setPadding(new Insets(14, 20, 14, 20));
        tableHeader.setAlignment(Pos.CENTER_LEFT);
        tableHeader.setStyle(
            "-fx-background-color: #f8fafc;" +
            "-fx-border-color: #e2e8f0;" +
            "-fx-border-width: 0 0 1 0;"
        );
        Label tableTitle = new Label("Daftar Pelanggan");
        tableTitle.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #334155;");
        Region thSpacer = new Region();
        HBox.setHgrow(thSpacer, Priority.ALWAYS);
        Label tableHint = new Label("Klik baris untuk memilih");
        tableHint.setStyle("-fx-font-size: 11px; -fx-text-fill: #94a3b8;");
        tableHeader.getChildren().addAll(tableTitle, thSpacer, tableHint);

        // === TABLE ===
        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(46);   // tinggi per baris
        table.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-border-color: transparent;" +
            "-fx-table-cell-border-color: transparent;" +
            "-fx-padding: 0;"
        );

        // Placeholder modern saat data kosong
        VBox emptyPlaceholder = new VBox(10);
        emptyPlaceholder.setAlignment(Pos.CENTER);
        Label emptyIcon = new Label("?");
        emptyIcon.setStyle("-fx-font-size: 36px; -fx-text-fill: #cbd5e1;");
        Label emptyText = new Label("Belum ada data pelanggan");
        emptyText.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #94a3b8;");
        Label emptyHint = new Label("Klik tombol '+ Tambah Pelanggan' untuk menambahkan data");
        emptyHint.setStyle("-fx-font-size: 12px; -fx-text-fill: #cbd5e1;");
        emptyPlaceholder.getChildren().addAll(emptyIcon, emptyText, emptyHint);
        table.setPlaceholder(emptyPlaceholder);

        // === ROW FACTORY: alternating colors + hover + selected ===
        table.setRowFactory(tv -> {
            TableRow<Pelanggan> row = new TableRow<>() {
                @Override
                protected void updateItem(Pelanggan item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setStyle("-fx-background-color: transparent;");
                    } else if (!isSelected()) {
                        updateRowStyle(this);
                    }
                }
            };
            row.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
                if (!row.isEmpty()) {
                    if (isSelected) {
                        row.setStyle(
                            "-fx-background-color: #dbeafe;" +
                            "-fx-border-color: transparent;"
                        );
                    } else {
                        updateRowStyle(row);
                    }
                }
            });
            row.setOnMouseEntered(e -> {
                if (!row.isEmpty() && !row.isSelected()) {
                    row.setStyle("-fx-background-color: #f0f9ff; -fx-cursor: hand;");
                }
            });
            row.setOnMouseExited(e -> {
                if (!row.isEmpty() && !row.isSelected()) {
                    updateRowStyle(row);
                }
            });
            return row;
        });

        // === Kolom NO ===
        TableColumn<Pelanggan, String> noCol = new TableColumn<>("No");
        noCol.setPrefWidth(55);
        noCol.setMaxWidth(55);
        noCol.setResizable(false);
        noCol.setCellValueFactory(col -> {
            int idx = table.getItems().indexOf(col.getValue()) + 1;
            return new SimpleStringProperty(String.valueOf(idx));
        });
        noCol.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setAlignment(Pos.CENTER);
                    setStyle("-fx-text-fill: #64748b; -fx-font-size: 13px; -fx-font-weight: bold;");
                }
            }
        });

        // === Kolom NAMA ===
        TableColumn<Pelanggan, String> namaCol = new TableColumn<>("Nama");
        namaCol.setCellValueFactory(new PropertyValueFactory<>("nama"));
        namaCol.setPrefWidth(200);
        namaCol.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item);
                setAlignment(Pos.CENTER_LEFT);
            }
        });

        // === Kolom ALAMAT ===
        TableColumn<Pelanggan, String> alamatCol = new TableColumn<>("Alamat");
        alamatCol.setCellValueFactory(new PropertyValueFactory<>("alamat"));
        alamatCol.setPrefWidth(240);
        alamatCol.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item);
                setAlignment(Pos.CENTER_LEFT);
            }
        });

        // === Kolom TELEPON ===
        TableColumn<Pelanggan, String> teleponCol = new TableColumn<>("No Telepon");
        teleponCol.setCellValueFactory(new PropertyValueFactory<>("telepon"));
        teleponCol.setPrefWidth(150);
        teleponCol.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item);
                setAlignment(Pos.CENTER_LEFT);
            }
        });

        // === Kolom STATUS ===
        TableColumn<Pelanggan, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusCol.setPrefWidth(110);
        statusCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setGraphic(null); return; }
                boolean isAktif = item.equalsIgnoreCase("Aktif");
                Label badge = new Label(isAktif ? "● Aktif" : "● Tidak Aktif");
                badge.setStyle(
                    "-fx-background-color: " + (isAktif ? "#dcfce7" : "#fee2e2") + ";" +
                    "-fx-text-fill: " + (isAktif ? "#16a34a" : "#dc2626") + ";" +
                    "-fx-font-size: 11px;" +
                    "-fx-font-weight: bold;" +
                    "-fx-padding: 4 10 4 10;" +
                    "-fx-background-radius: 20px;"
                );
                setGraphic(badge);
                setText(null);
                setAlignment(Pos.CENTER);
            }
        });

        // === Kolom AKSI ===
        TableColumn<Pelanggan, Void> aksiCol = new TableColumn<>("Aksi");
        aksiCol.setPrefWidth(160);
        aksiCol.setResizable(false);
        aksiCol.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn  = new Button("Edit");
            private final Button hapusBtn = new Button("Hapus");
            private final HBox btnBox = new HBox(6, editBtn, hapusBtn);
            {
                btnBox.setAlignment(Pos.CENTER);
                styleActionBtn(editBtn, "#2563eb", "#dbeafe");
                styleActionBtn(hapusBtn, "#dc2626", "#fee2e2");
                editBtn.setOnAction(e -> {
                    Pelanggan p = getTableView().getItems().get(getIndex());
                    showEditDialog(p);
                });
                hapusBtn.setOnAction(e -> {
                    Pelanggan p = getTableView().getItems().get(getIndex());
                    showHapusDialog(p);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btnBox);
                setStyle("-fx-alignment: center;");
            }
        });

        table.getColumns().addAll(noCol, namaCol, alamatCol, teleponCol, statusCol, aksiCol);
        table.setItems(pelangganList);
        VBox.setVgrow(table, Priority.ALWAYS);

        card.getChildren().addAll(tableHeader, table);
        VBox.setVgrow(card, Priority.ALWAYS);

        return card;
    }

    /** Alternating row color (zebra striping) */
    private void updateRowStyle(TableRow<Pelanggan> row) {
        if (row.getIndex() % 2 == 0) {
            row.setStyle("-fx-background-color: white;");
        } else {
            row.setStyle("-fx-background-color: #f8fafc;");
        }
    }

    /** Style tombol Edit / Hapus di kolom Aksi */
    private void styleActionBtn(Button btn, String textColor, String bgColor) {
        String base = "-fx-background-color: " + bgColor + ";" +
                      "-fx-text-fill: " + textColor + ";" +
                      "-fx-font-size: 11px; -fx-font-weight: bold;" +
                      "-fx-background-radius: 6px; -fx-cursor: hand;" +
                      "-fx-padding: 5 12 5 12;";
        btn.setStyle(base);
        btn.setOnMouseEntered(e -> btn.setStyle(base.replace(bgColor, textColor.replace("#", "#") + "22").replace(textColor, textColor)));
        btn.setOnMouseExited(e -> btn.setStyle(base));
    }

    // styleColumn sudah digantikan oleh cell factory individual per kolom

    private void loadData() {
        pelangganList.clear();
        List<Pelanggan> data = controller.getAllPelanggan();
        pelangganList.addAll(data);
        updateTotal();
    }

    private void searchData(String keyword) {
        pelangganList.clear();
        List<Pelanggan> data = controller.searchPelanggan(keyword);
        pelangganList.addAll(data);
        updateTotal();
    }

    private void updateTotal() {
        totalLabel.setText(pelangganList.size() + " Pelanggan");
    }

    // ===== DIALOG TAMBAH =====
    private void showTambahDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Tambah Pelanggan");
        dialog.setHeaderText(null);

        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setStyle(
            "-fx-background-color: #0f172a;" +
            "-fx-border-color: #334155;" +
            "-fx-border-radius: 12;" +
            "-fx-background-radius: 12;"
        );
        dialogPane.setPrefWidth(420);

        VBox form = createForm(null);
        dialogPane.setContent(form);

        ButtonType simpanType = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
        ButtonType batalType = new ButtonType("Batal", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialogPane.getButtonTypes().addAll(simpanType, batalType);

        Button simpanBtn = (Button) dialogPane.lookupButton(simpanType);
        simpanBtn.setStyle(
            "-fx-background-color: #3b82f6;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
        );

        Button batalBtn = (Button) dialogPane.lookupButton(batalType);
        batalBtn.setStyle(
            "-fx-background-color: #334155;" +
            "-fx-text-fill: #94a3b8;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
        );

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == simpanType) {
            TextField namaF = (TextField) form.lookup("#namaField");
            TextField teleponF = (TextField) form.lookup("#teleponField");
            TextField alamatF = (TextField) form.lookup("#alamatField");
            ComboBox<String> statusF = (ComboBox<String>) form.lookup("#statusField");

            if (namaF.getText().trim().isEmpty()) {
                showAlert("Nama pelanggan tidak boleh kosong!");
                return;
            }

            Pelanggan p = new Pelanggan();
            p.setNama(namaF.getText().trim());
            p.setTelepon(teleponF.getText().trim());
            p.setAlamat(alamatF.getText().trim());
            p.setStatus(statusF.getValue());

            if (controller.tambahPelanggan(p)) {
                loadData();
                showSuccess("Pelanggan berhasil ditambahkan!");
            } else {
                showAlert("Gagal menambahkan pelanggan.");
            }
        }
    }

    // ===== DIALOG EDIT =====
    private void showEditDialog(Pelanggan pelanggan) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Edit Pelanggan");
        dialog.setHeaderText(null);

        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.setStyle(
            "-fx-background-color: #0f172a;" +
            "-fx-border-color: #334155;" +
            "-fx-border-radius: 12;" +
            "-fx-background-radius: 12;"
        );
        dialogPane.setPrefWidth(420);

        VBox form = createForm(pelanggan);
        dialogPane.setContent(form);

        ButtonType updateType = new ButtonType("Update", ButtonBar.ButtonData.OK_DONE);
        ButtonType batalType = new ButtonType("Batal", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialogPane.getButtonTypes().addAll(updateType, batalType);

        Button updateBtn = (Button) dialogPane.lookupButton(updateType);
        updateBtn.setStyle(
            "-fx-background-color: #10b981;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
        );

        Button batalBtn = (Button) dialogPane.lookupButton(batalType);
        batalBtn.setStyle(
            "-fx-background-color: #334155;" +
            "-fx-text-fill: #94a3b8;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
        );

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == updateType) {
            TextField namaF = (TextField) form.lookup("#namaField");
            TextField teleponF = (TextField) form.lookup("#teleponField");
            TextField alamatF = (TextField) form.lookup("#alamatField");
            ComboBox<String> statusF = (ComboBox<String>) form.lookup("#statusField");

            if (namaF.getText().trim().isEmpty()) {
                showAlert("Nama pelanggan tidak boleh kosong!");
                return;
            }

            pelanggan.setNama(namaF.getText().trim());
            pelanggan.setTelepon(teleponF.getText().trim());
            pelanggan.setAlamat(alamatF.getText().trim());
            pelanggan.setStatus(statusF.getValue());

            if (controller.updatePelanggan(pelanggan)) {
                loadData();
                showSuccess("Pelanggan berhasil diperbarui!");
            } else {
                showAlert("Gagal memperbarui pelanggan.");
            }
        }
    }

    // ===== DIALOG HAPUS =====
    private void showHapusDialog(Pelanggan pelanggan) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Konfirmasi Hapus");
        alert.setHeaderText("Hapus Pelanggan?");
        alert.setContentText("Apakah Anda yakin ingin menghapus pelanggan \"" + pelanggan.getNama() + "\"?\nAksi ini tidak dapat dibatalkan.");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (controller.deletePelanggan(pelanggan.getId())) {
                    loadData();
                    showSuccess("Pelanggan berhasil dihapus!");
                } else {
                    showAlert("Gagal menghapus pelanggan.");
                }
            }
        });
    }

    // ===== FORM HELPER =====
    private VBox createForm(Pelanggan existing) {
        VBox form = new VBox(16);
        form.setPadding(new Insets(20));
        form.setStyle("-fx-background-color: #0f172a;");

        Label titleLabel = new Label(existing == null ? "Data Pelanggan Baru" : "Edit Data Pelanggan");
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");

        // Nama
        VBox namaBox = new VBox(6);
        Label namaLbl = new Label("Nama Lengkap *");
        namaLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #94a3b8; -fx-font-weight: bold;");
        TextField namaField = new TextField(existing != null ? existing.getNama() : "");
        namaField.setId("namaField");
        namaField.setPromptText("Masukkan nama pelanggan");
        styleDialogField(namaField);
        namaBox.getChildren().addAll(namaLbl, namaField);

        // Telepon
        VBox teleponBox = new VBox(6);
        Label teleponLbl = new Label("No Telepon");
        teleponLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #94a3b8; -fx-font-weight: bold;");
        TextField teleponField = new TextField(existing != null ? existing.getTelepon() : "");
        teleponField.setId("teleponField");
        teleponField.setPromptText("Contoh: 0812-3456-7890");
        styleDialogField(teleponField);
        teleponBox.getChildren().addAll(teleponLbl, teleponField);

        // Alamat
        VBox alamatBox = new VBox(6);
        Label alamatLbl = new Label("Alamat");
        alamatLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #94a3b8; -fx-font-weight: bold;");
        TextField alamatField = new TextField(existing != null ? existing.getAlamat() : "");
        alamatField.setId("alamatField");
        alamatField.setPromptText("Masukkan alamat pelanggan");
        styleDialogField(alamatField);
        alamatBox.getChildren().addAll(alamatLbl, alamatField);

        // Status
        VBox statusBox = new VBox(6);
        Label statusLbl = new Label("Status");
        statusLbl.setStyle("-fx-font-size: 12px; -fx-text-fill: #94a3b8; -fx-font-weight: bold;");
        ComboBox<String> statusField = new ComboBox<>();
        statusField.setId("statusField");
        statusField.getItems().addAll("Aktif", "Tidak Aktif");
        statusField.setValue(existing != null && existing.getStatus() != null ? existing.getStatus() : "Aktif");
        statusField.setMaxWidth(Double.MAX_VALUE);
        statusField.setStyle(
            "-fx-background-color: #1e293b;" +
            "-fx-text-fill: white;" +
            "-fx-border-color: #334155;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-font-size: 13px;"
        );
        // Pastikan teks nilai terpilih terlihat (button-cell & list-cell)
        statusField.setButtonCell(new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle(
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 13px;" +
                        "-fx-background-color: transparent;"
                    );
                }
            }
        });
        statusField.setPrefHeight(40);
        statusBox.getChildren().addAll(statusLbl, statusField);

        form.getChildren().addAll(titleLabel, namaBox, teleponBox, alamatBox, statusBox);
        return form;
    }

    private void styleDialogField(TextField field) {
        field.setStyle(
            "-fx-background-color: #1e293b;" +
            "-fx-text-fill: white;" +
            "-fx-prompt-text-fill: #475569;" +
            "-fx-border-color: #334155;" +
            "-fx-border-width: 1;" +
            "-fx-border-radius: 8;" +
            "-fx-background-radius: 8;" +
            "-fx-padding: 8 12 8 12;" +
            "-fx-font-size: 13px;"
        );
        field.setPrefHeight(40);
        field.setMaxWidth(Double.MAX_VALUE);
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Berhasil");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
