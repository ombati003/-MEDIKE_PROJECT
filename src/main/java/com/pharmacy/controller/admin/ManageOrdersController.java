package com.pharmacy.controller.admin;

import com.pharmacy.dao.OrderDAO;
import com.pharmacy.dao.OrderDAOImpl;
import com.pharmacy.model.Order;
import com.pharmacy.model.OrderItem;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.sql.SQLException;

public class ManageOrdersController {
    @FXML
    private TableView<Order> ordersTable;
    @FXML
    private TableColumn<Order, Integer> orderIdColumn;
    @FXML
    private TableColumn<Order, Integer> patientIdColumn;
    @FXML
    private TableColumn<Order, LocalDateTime> orderDateColumn;
    @FXML
    private TableColumn<Order, BigDecimal> totalAmountColumn;
    @FXML
    private TableColumn<Order, String> statusColumn;
    
    @FXML
    private TableView<OrderItem> orderItemsTable;
    @FXML
    private TableColumn<OrderItem, String> medicineNameColumn;
    @FXML
    private TableColumn<OrderItem, Integer> quantityColumn;
    @FXML
    private TableColumn<OrderItem, BigDecimal> priceColumn;
    
    @FXML
    private ComboBox<String> statusFilter;
    
    private OrderDAO orderDAO;
    private ObservableList<Order> orders;
    private ObservableList<OrderItem> orderItems;

    @FXML
    public void initialize() throws SQLException {
        orderDAO = new OrderDAOImpl();
        orders = FXCollections.observableArrayList();
        orderItems = FXCollections.observableArrayList();
        
        setupTables();
        setupStatusFilter();
        loadOrders();
        
        // Add listener for order selection
        ordersTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                if (newValue != null) {
                    loadOrderItems(newValue.getOrderId());
                }
            }
        );
    }

    private void setupTables() {
        // Setup orders table
        orderIdColumn.setCellValueFactory(new PropertyValueFactory<>("orderId"));
        patientIdColumn.setCellValueFactory(new PropertyValueFactory<>("patientId"));
        orderDateColumn.setCellValueFactory(new PropertyValueFactory<>("orderDate"));
        totalAmountColumn.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        // Setup order items table
        medicineNameColumn.setCellValueFactory(
            cellData -> new SimpleStringProperty(cellData.getValue().getMedicine().getName())
        );
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("pricePerUnit"));
    }

    private void setupStatusFilter() {
        statusFilter.getItems().addAll(
            "All",
            "PENDING",
            "PROCESSING",
            "SHIPPED",
            "DELIVERED",
            "CANCELLED"
        );
        statusFilter.setValue("All");
        
        statusFilter.setOnAction(event -> filterOrders());
    }

    private void loadOrders() {
        orders.clear();
        orders.addAll(orderDAO.getAllOrders());
        ordersTable.setItems(orders);
    }

    private void loadOrderItems(int orderId) {
        orderItems.clear();
        orderItems.addAll(orderDAO.getOrderItems(orderId));
        orderItemsTable.setItems(orderItems);
    }

    private void filterOrders() {
        String status = statusFilter.getValue();
        if ("All".equals(status)) {
            loadOrders();
        } else {
            orders.clear();
            orders.addAll(orderDAO.getOrdersByStatus(status));
        }
    }

    @FXML
    private void handleUpdateStatus() {
        Order selectedOrder = ordersTable.getSelectionModel().getSelectedItem();
        if (selectedOrder == null) {
            showAlert("Please select an order first.");
            return;
        }

        String[] statuses = {"PENDING", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED"};
        ChoiceDialog<String> dialog = new ChoiceDialog<>(selectedOrder.getStatus(), statuses);
        dialog.setTitle("Update Order Status");
        dialog.setHeaderText("Select new status for Order #" + selectedOrder.getOrderId());
        dialog.setContentText("Status:");

        dialog.showAndWait().ifPresent(newStatus -> {
            selectedOrder.setStatus(newStatus);
            orderDAO.updateOrder(selectedOrder);
            loadOrders();
        });
    }

    @FXML
    private void handleDeleteOrder() {
        Order selectedOrder = ordersTable.getSelectionModel().getSelectedItem();
        if (selectedOrder == null) {
            showAlert("Please select an order first.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Order");
        alert.setHeaderText("Delete Order #" + selectedOrder.getOrderId());
        alert.setContentText("Are you sure you want to delete this order?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                orderDAO.deleteOrder(selectedOrder.getOrderId());
                loadOrders();
                orderItems.clear();
            }
        });
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}