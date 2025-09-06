package com.pharmacy.controller.patient;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ResourceBundle;
import com.pharmacy.util.AlertHelper;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

public class OrderConfirmationController implements Initializable {

  @FXML
  private Label orderIdLabel;
  @FXML
  private Button viewReceiptButton;
  @FXML
  private Button downloadReceiptButton;
  @FXML
  private Button closeButton;

  private String receiptPath;
  private Runnable onCloseHandler;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    // Nothing to initialize
  }

  public void initData(int orderId, String receiptPath) {
    this.receiptPath = receiptPath;
    orderIdLabel.setText(String.valueOf(orderId));
  }

  public void setOnCloseHandler(Runnable handler) {
    this.onCloseHandler = handler;
  }

  @FXML
  private void handleViewReceipt() {
    try {
      File pdfFile = new File(receiptPath);
      if (pdfFile.exists()) {
        // Check if Desktop is supported on the platform
        if (Desktop.isDesktopSupported()) {
          Desktop desktop = Desktop.getDesktop();
          if (desktop.isSupported(Desktop.Action.OPEN)) {
            desktop.open(pdfFile);
          } else {
            AlertHelper.showErrorAlert("Error", "Opening PDFs is not supported on this platform.");
          }
        } else {
          AlertHelper.showErrorAlert("Error", "Desktop operations are not supported on this platform.");
        }
      } else {
        AlertHelper.showErrorAlert("Error", "Receipt file not found at: " + receiptPath);
      }
    } catch (IOException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Could not open receipt: " + e.getMessage());
    }
  }

  @FXML
  private void handleDownloadReceipt() {
    try {
      DirectoryChooser directoryChooser = new DirectoryChooser();
      directoryChooser.setTitle("Save Receipt");
      File selectedDirectory = directoryChooser.showDialog(closeButton.getScene().getWindow());

      if (selectedDirectory != null) {
        File sourceFile = new File(receiptPath);
        if (sourceFile.exists()) {
          String fileName = sourceFile.getName();
          Path targetPath = Paths.get(selectedDirectory.getAbsolutePath(), fileName);
          Files.copy(sourceFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);

          AlertHelper.showInformationAlert("Success",
              "Receipt saved to: " + targetPath.toString());
        } else {
          AlertHelper.showErrorAlert("Error", "Receipt file not found.");
        }
      }
    } catch (IOException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Could not save receipt: " + e.getMessage());
    }
  }

  @FXML
  private void handleClose() {
    if (onCloseHandler != null) {
      onCloseHandler.run();
    }
    ((Stage) closeButton.getScene().getWindow()).close();
  }
}