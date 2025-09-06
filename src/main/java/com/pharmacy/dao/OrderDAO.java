package com.pharmacy.dao;

import com.pharmacy.model.Order;
import com.pharmacy.model.OrderItem;

import java.util.List;

public interface OrderDAO {
    List<Order> getAllOrders();
    Order getOrderById(int orderId);
    int createOrder(Order order);
    void updateOrder(Order order);
    void deleteOrder(int orderId);
    List<Order> getOrdersByPatientId(int patientId);
    List<Order> getOrdersByStatus(String status);
    void addOrderItem(int orderId, OrderItem item);
    void updateOrderItem(OrderItem item);
    void deleteOrderItem(int itemId);
    List<OrderItem> getOrderItems(int orderId);
}
