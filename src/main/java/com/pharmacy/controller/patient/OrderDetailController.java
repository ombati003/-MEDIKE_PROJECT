package com.pharmacy.controller.patient;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

import com.pharmacy.model.Order;
import com.pharmacy.model.OrderItem;
import com.pharmacy.service.patient.OrderService;
import com.pharmacy.service.patient.PaymentService;
import com.pharmacy.util.AlertHelper;
import com.pharmacy.util.PDFGenerator;
import com.pharmacy.util.SessionManager;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

public class OrderDetailController implements Initializable {

  @FXML
  private Label orderIdLabel;
  @FXML
  private Label orderDateLabel;
  @FXML
  private Label statusLabel;
  @FXML
  private Label prescriptionIdLabel;
  @FXML
  private TableView<OrderItem> orderItemsTable;
  @FXML
  private TableColumn<OrderItem, String> medicineNameColumn;
  @FXML
  private TableColumn<OrderItem, Integer> quantityColumn;
  @FXML
  private TableColumn<OrderItem, String> priceColumn;
  @FXML
  private TableColumn<OrderItem, String> totalColumn;
  @FXML
  private Label consultationFeeLabel;
  @FXML
  private Label subtotalLabel;
  @FXML
  private Label totalLabel;
  @FXML
  private TextArea addressTextArea;
  @FXML
  private Button viewReceiptButton;
  @FXML
  private Button closeButton;
  @FXML
  private Button confirmDeliveryButton; 

  private Order order;
  private OrderService orderService;
  private PaymentService paymentService;
  private final BigDecimal CONSULTATION_FEE = new BigDecimal("200.00");
  private String receiptPath;
  private Runnable onStatusChangeHandler; 

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    orderService = new OrderService();
    paymentService = new PaymentService();

    // Configure table columns
    medicineNameColumn.setCellValueFactory(cellData -> {
      if (cellData.getValue().getMedicine() != null) {
        return new SimpleStringProperty(cellData.getValue().getMedicine().getName());
      }
      return new SimpleStringProperty("");
    });

    quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));

    priceColumn.setCellValueFactory(cellData -> {
      if (cellData.getValue().getPricePerUnit() != null) {
        return new SimpleStringProperty(
            NumberFormat.getCurrencyInstance().format(cellData.getValue().getPricePerUnit()));
      }
      return new SimpleStringProperty("");
    });

    totalColumn.setCellValueFactory(cellData -> {
      if (cellData.getValue().getPricePerUnit() != null) {
        BigDecimal total = cellData.getValue().getPricePerUnit()
            .multiply(new BigDecimal(cellData.getValue().getQuantity()));
        return new SimpleStringProperty(NumberFormat.getCurrencyInstance().format(total));
      }
      return new SimpleStringProperty("");
    });
  }

  public void initData(Order order) {
    this.order = order;

    orderIdLabel.setText("Order #" + order.getOrderId());

    if (order.getOrderDate() != null) {
      orderDateLabel.setText(order.getOrderDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
    }

    statusLabel.setText(order.getStatus());

    if (order.getPrescriptionId() != null) {
      prescriptionIdLabel.setText(order.getPrescriptionId().toString());
    } else {
      prescriptionIdLabel.setText("N/A");
    }

    addressTextArea.setText(order.getDeliveryAddress());

    // Load order items
    loadOrderItems();

    // Check if receipt exists
    try {
      String receiptFilePath = paymentService.getReceiptPath(order.getOrderId());
      if (receiptFilePath != null && !receiptFilePath.isEmpty()) {
        this.receiptPath = receiptFilePath;
      } else {
        // Generate receipt if it doesn't exist
        this.receiptPath = generateReceipt();
      }
    } catch (SQLException | IOException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Could not load receipt information: " + e.getMessage());
      viewReceiptButton.setDisable(true);
    }

    // Configure the confirm delivery button's visibility based on order status
    updateConfirmDeliveryButtonVisibility();
  }

  // Set callback for when order status changes
  public void setOnStatusChangeHandler(Runnable handler) {
    this.onStatusChangeHandler = handler;
  }

  private void updateConfirmDeliveryButtonVisibility() {
    if (confirmDeliveryButton != null) {
      boolean shouldShow = "SHIPPED".equals(order.getStatus());
      confirmDeliveryButton.setVisible(shouldShow);
      confirmDeliveryButton.setManaged(shouldShow);  
    }
  }

  private void loadOrderItems() {
    try {
      // Fetch order items with medicine details
      List<OrderItem> items = orderService.getOrderItemsWithDetails(order.getOrderId());
      order.setOrderItems(items);

      orderItemsTable.setItems(FXCollections.observableArrayList(items));

      // Calculate subtotal
      BigDecimal subtotal = BigDecimal.ZERO;
      for (OrderItem item : items) {
        BigDecimal itemTotal = item.getPricePerUnit().multiply(new BigDecimal(item.getQuantity()));
        subtotal = subtotal.add(itemTotal);
      }

      subtotalLabel.setText(NumberFormat.getCurrencyInstance().format(subtotal));

      // Consultation fee is fixed at $500
      consultationFeeLabel.setText(NumberFormat.getCurrencyInstance().format(CONSULTATION_FEE));

      // Total amount
      BigDecimal total = subtotal.add(CONSULTATION_FEE);
      totalLabel.setText(NumberFormat.getCurrencyInstance().format(total));

    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Could not load order items: " + e.getMessage());
    }
  }

  private String generateReceipt() throws IOException {
    // Get doctor name from prescription if available
    String doctorName = "N/A";

    return PDFGenerator.generateOrderReceipt(order.getOrderId(),
        order.getPrescriptionId() != null ? order.getPrescriptionId() : 0, doctorName, order.getDeliveryAddress(),
        order.getOrderItems(), order.getTotalAmount().subtract(CONSULTATION_FEE), CONSULTATION_FEE);
  }

  @FXML
  private void handleViewReceipt() {
    try {
      File pdfFile = new File(receiptPath);
      if (pdfFile.exists()) {
        // First check if the file is accessible
        if (!pdfFile.canRead()) {
          AlertHelper.showErrorAlert("Error", "Cannot read the receipt file.");
          return;
        }

        // Try opening the file using system default application
        try {
          ProcessBuilder pb = new ProcessBuilder();
          if (System.getProperty("os.name").toLowerCase().contains("windows")) {
            pb.command("cmd.exe", "/c", receiptPath);
          } else {
            pb.command("xdg-open", receiptPath);
          }
          pb.start();
        } catch (Exception e) {
          // Fall back to Desktop.open if ProcessBuilder fails
          if (Desktop.isDesktopSupported()) {
            Desktop desktop = Desktop.getDesktop();
            if (desktop.isSupported(Desktop.Action.OPEN)) {
              desktop.open(pdfFile);
            } else {
              AlertHelper.showErrorAlert("Error",
                  "Opening PDFs is not supported directly. You can find the file at: " + receiptPath);
            }
          } else {
            AlertHelper.showErrorAlert("Error",
                "Desktop operations are not supported. You can find the file at: " + receiptPath);
          }
        }
      } else {
        AlertHelper.showErrorAlert("Error", "Receipt file not found at: " + receiptPath);
      }
    } catch (Exception e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error",
          "Could not open receipt: " + e.getMessage() + "\nYou can manually open the file at: " + receiptPath);
    }
  }

  @FXML
  private void handleConfirmDelivery() {
    boolean confirmed = AlertHelper.showConfirmationAlert("Confirm Delivery",
        "Are you sure you want to confirm that you have received this order? This will update the order status to DELIVERED.");

    if (confirmed) {
      try {
        // Update order status in database
        orderService.updateOrderStatus(order.getOrderId(), "DELIVERED");

        // Send notification to admin
        sendDeliveryConfirmationNotification();

        // Update local order status
        order.setStatus("DELIVERED");
        statusLabel.setText("DELIVERED");

        // Update button visibility
        updateConfirmDeliveryButtonVisibility();

        // Show success message
        AlertHelper.showInformationAlert("Delivery Confirmed",
            "Thank you for confirming your delivery. Your order is now marked as delivered.");

        // Call the status change handler if provided
        if (onStatusChangeHandler != null) {
          onStatusChangeHandler.run();
        }

      } catch (SQLException e) {
        e.printStackTrace();
        AlertHelper.showErrorAlert("Error", "Failed to update order status: " + e.getMessage());
      }
    }
  }

  private void sendDeliveryConfirmationNotification() {
    try {
      // Get current user info
      int userId = SessionManager.getCurrentUser().getId();
      String username = SessionManager.getCurrentUser().getUsername();

      String message = "User " + username + " has confirmed delivery for Order #" + order.getOrderId();

      // Get admin ID (assuming admin ID is 1 as per your SQL data)
      int adminId = 1;

      // Insert into chat_logs
      orderService.sendNotificationToAdmin(adminId, userId, message);

    } catch (Exception e) {
      // Just log the error but don't show to user
      e.printStackTrace();
      System.err.println("Failed to send admin notification: " + e.getMessage());
    }
  }

  @FXML
  private void handleClose() {
    ((Stage) closeButton.getScene().getWindow()).close();
  }
}