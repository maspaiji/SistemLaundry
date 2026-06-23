package modules.dashboard.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

// tambahan fxml loader
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.AnchorPane;

public class DashboardController {

    @FXML
    private Label lblTotalPelanggan;

    @FXML
    private Label lblTotalTransaksi;

    @FXML
    private Label lblLaundryProses;

    @FXML
    private Label lblLaundrySelesai;

    @FXML
    private Label lblPendapatan;

    // fxml loader
    @FXML
    private AnchorPane contentPane;

    @FXML
    public void initialize() {

        // DATA DUMMY SEMENTARA

        lblTotalPelanggan.setText("125");

        lblTotalTransaksi.setText("542");

        lblLaundryProses.setText("18");

        lblLaundrySelesai.setText("27");

        lblPendapatan.setText("Rp 2.450.000");
    }

    // transaksi
    @FXML
    public void openTransaksi() {

        try {

            Parent root = FXMLLoader.load(
                    getClass().getResource(
                            "/modules/transaksi/view/transaksi.fxml"));

            contentPane.getChildren().clear();

            contentPane.getChildren().add(root);

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}