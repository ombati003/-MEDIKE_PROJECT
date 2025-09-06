package com.pharmacy.controller.patient;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

import com.pharmacy.model.Order;
import com.pharmacy.service.patient.OrderService;
import com.pharmacy.util.AlertHelper;
import com.pharmacy.util.DbConnection;
import com.pharmacy.util.SessionManager;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class MyOrdersController implements Initializable {

  @FXML
  private TableView<Order> ordersTable;
  @FXML
  private TableColumn<Order, Integer> idColumn;
  @FXML
  private TableColumn<Order, String> dateColumn;
  @FXML
  private TableColumn<Order, String> prescriptionColumn;
  @FXML
  private TableColumn<Order, String> amountColumn;
  @FXML
  private TableColumn<Order, String> statusColumn;
  @FXML
  private TableColumn<Order, Void> actionsColumn;
  @FXML
  private ComboBox<String> statusFilter;

  private OrderService orderService;
  private ObservableList<Order> ordersList = FXCollections.observableArrayList();
  private int currentPatientId;

  @Override
  public void initialize(URL location, ResourceBundle resources) {
    orderService = new OrderService();

    // Get the correct patient ID from the user ID
    try {
      int userId = SessionManager.getCurrentUser().getId();
      String sql = "SELECT id FROM patients WHERE user_id = ?";

      try (Connection conn = DbConnection.getConnection();
          PreparedStatement pstmt = conn.prepareStatement(sql)) {

        pstmt.setInt(1, userId);

        try (ResultSet rs = pstmt.executeQuery()) {
          if (rs.next()) {
            currentPatientId = rs.getInt("id");
          } else {
            AlertHelper.showErrorAlert("Error", "No patient record found for the current user.");
            return;
          }
        }
      }
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Failed to retrieve patient information: " + e.getMessage());
      return;
    }

    // Initialize status filter options
    statusFilter.setItems(FXCollections.observableArrayList(
        "All", "PENDING", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED"));
    statusFilter.setValue("All");

    // Configure table columns
    idColumn.setCellValueFactory(new PropertyValueFactory<>("orderId"));

    dateColumn.setCellValueFactory(cellData -> {
      if (cellData.getValue().getOrderDate() != null) {
        return new SimpleStringProperty(
            cellData.getValue().getOrderDate().format(
                DateTimeFormatter.ofPattern("yyyy-MM-dd")));
      }
      return new SimpleStringProperty("");
    });

    prescriptionColumn.setCellValueFactory(cellData -> {
      Integer prescriptionId = cellData.getValue().getPrescriptionId();
      return new SimpleStringProperty(prescriptionId != null ? prescriptionId.toString() : "N/A");
    });

    amountColumn.setCellValueFactory(cellData -> {
      if (cellData.getValue().getTotalAmount() != null) {
        return new SimpleStringProperty(
            NumberFormat.getCurrencyInstance().format(cellData.getValue().getTotalAmount()));
      }
      return new SimpleStringProperty("");
    });

    statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

    setupActionsColumn();

    // Add listeners for filters
    statusFilter.valueProperty().addListener((obs, oldVal, newVal) -> handleSearch());

    // Load initial data
    loadOrders();
  }

  private void setupActionsColumn() {
    actionsColumn.setCellFactory(col -> {
      return new TableCell<Order, Void>() {
        private final Button viewBtn = new Button("View");
        private final Button trackBtn = new Button("Track");

        {
          viewBtn.getStyleClass().add("table-btn");
          trackBtn.getStyleClass().add("table-btn");

          viewBtn.setOnAction(event -> {
            Order order = getTableView().getItems().get(getIndex());
            viewOrderDetails(order);
          });

          trackBtn.setOnAction(event -> {
            Order order = getTableView().getItems().get(getIndex());
            trackOrder(order);
          });
        }

        @Override
        protected void updateItem(Void item, boolean empty) {
          super.updateItem(item, empty);
          if (empty) {
            setGraphic(null);
          } else {
            Order order = getTableView().getItems().get(getIndex());
            String status = order.getStatus();

            // Show track button for orders that are processing or shipped
            if ("PROCESSING".equals(status) || "SHIPPED".equals(status)) {
              HBox buttons = new HBox(5, viewBtn, trackBtn);
              setGraphic(buttons);
            } else {
              setGraphic(viewBtn);
            }
          }
        }
      };
    });
  }

  private void loadOrders() {
    try {
      List<Order> orders = orderService.getOrdersForPatient(currentPatientId);
      ordersList.setAll(orders);
      ordersTable.setItems(ordersList);
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Failed to load orders: " + e.getMessage());
    }
  }

  @FXML
  private void handleSearch() {
    try {
      String status = "All".equals(statusFilter.getValue()) ? null : statusFilter.getValue();

      List<Order> orders = orderService.searchOrdersByStatus(currentPatientId, status);

      ordersList.setAll(orders);
    } catch (SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Search Error", "Failed to search orders: " + e.getMessage());
    }
  }

  @FXML
  private void handleReset() {
    statusFilter.setValue("All");
    loadOrders();
  }

  @FXML
  private void handleRefresh() {
    loadOrders();
  }

  private void viewOrderDetails(Order order) {
    try {
      // First, get the full order with items from the database
      Order fullOrder = orderService.getOrderById(order.getOrderId());
      if (fullOrder == null) {
        AlertHelper.showErrorAlert("Error", "Order details not found.");
        return;
      }

      FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/patient/order_detail.fxml"));
      Parent root = loader.load();

      // Initialize the controller
      OrderDetailController controller = loader.getController();
      controller.initData(fullOrder);

      Stage stage = new Stage();
      stage.initModality(Modality.APPLICATION_MODAL);
      stage.setTitle("Order Details");
      stage.setMinWidth(800);
      stage.setMinHeight(600);

      Scene scene = new Scene(root);

      // Only apply stylesheet if needed, and handle gracefully if it fails
      try {
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
      } catch (Exception e) {
        System.err.println("Could not load stylesheet: " + e.getMessage());
        // Continue without the stylesheet
      }

      stage.setScene(scene);
      stage.showAndWait();
    } catch (IOException | SQLException e) {
      e.printStackTrace();
      AlertHelper.showErrorAlert("Error", "Could not open order details: " + e.getMessage());
    }
  }

  private void trackOrder(Order order) {
    // Simulate tracking information with a simple dialog
    AlertHelper.showInformationAlert("Track Order",
        "Order #" + order.getOrderId() + " Status: " + order.getStatus() + "\n\n" +
            "Current Location: Distribution Center\n" +
            "Estimated Delivery: A few hours to a day\n\n" +
            "Your order is being processed and will be shipped soon.");
  }
}