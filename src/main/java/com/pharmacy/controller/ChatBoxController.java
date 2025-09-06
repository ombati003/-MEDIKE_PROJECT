package com.pharmacy.controller;

import com.pharmacy.model.ChatMessage;
import com.pharmacy.model.User;
import com.pharmacy.service.ChatService;
import com.pharmacy.service.AuthService;
import com.pharmacy.util.AlertHelper;
import com.pharmacy.util.SessionManager;
import com.pharmacy.websocket.WebSocketClient;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ChatBoxController {

    @FXML
    private ComboBox<User> recipientComboBox;
    @FXML
    private ListView<ChatMessage> messageListView;
    @FXML
    private TextField messageField;
    @FXML
    private Button sendButton;
    @FXML
    private Label connectionStatusLabel;

    private final ChatService chatService = new ChatService();
    private final AuthService authService = new AuthService();
    private User currentUser;
    private final ObservableList<ChatMessage> messages = FXCollections.observableArrayList();
    
    private WebSocketClient webSocketClient;
    private String serverUri = "ws://localhost:8025/pharmacy/chat";

    private static final Logger LOGGER = Logger.getLogger(ChatBoxController.class.getName());

    @FXML
    public void initialize() {
        loadUserSession();
    }

    private void loadUserSession() {
        try {
            currentUser = SessionManager.getCurrentUser();
            if (currentUser == null) {
                showAlert(Alert.AlertType.ERROR, "User session not found. Please log in again.");
                return;
            }

            setupRecipientComboBox();
            setupMessageListView();
            setupWebSocketConnection();

            sendButton.setOnAction(event -> handleSendMessage());
            messageField.setOnAction(event -> handleSendMessage());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error initializing chat", e);
            showAlert(Alert.AlertType.ERROR, "Error initializing chat.");
        }
    }

    private void setupWebSocketConnection() {
        // Create WebSocket client with message and status handlers
        webSocketClient = new WebSocketClient(
            // Message handler
            message -> Platform.runLater(() -> {
                // Add message to list if it's related to the selected recipient
                User recipient = recipientComboBox.getValue();
                if (recipient != null && 
                    ((message.getSenderId() == recipient.getId() && message.getReceiverId() == currentUser.getId()) ||
                     (message.getSenderId() == currentUser.getId() && message.getReceiverId() == recipient.getId()) ||
                     message.isSystemMessage())) {
                    messages.add(message);
                    messageListView.scrollTo(messages.size() - 1);
                    
                    // Mark received message as read
                    if (message.getReceiverId() == currentUser.getId() && !message.isRead()) {
                        chatService.markMessageAsRead(message.getChatId());
                    }
                }
            }),
            // Connection status handler
            status -> Platform.runLater(() -> {
                connectionStatusLabel.setText(status);
                // Update style based on connection status
                connectionStatusLabel.getStyleClass().removeAll("connected", "disconnected", "connecting");
                if (status.startsWith("Connected")) {
                    connectionStatusLabel.getStyleClass().add("connected");
                } else if (status.startsWith("Disconnected") || status.startsWith("Connection failed") || 
                           status.startsWith("Error") || status.startsWith("Not connected")) {
                    connectionStatusLabel.getStyleClass().add("disconnected");
                } else {
                    connectionStatusLabel.getStyleClass().add("connecting");
                }
            })
        );
        
        // Connect to WebSocket server
        webSocketClient.connect(serverUri);
    }

    @FXML
    private void handleRefresh() {
        // If client is disconnected, try to reconnect
        if (webSocketClient == null || !webSocketClient.isConnected()) {
            setupWebSocketConnection();
        }
        
        User recipient = recipientComboBox.getValue();
        if (recipient != null) {
            loadChatHistory(recipient);
        }
    }

    private void setupRecipientComboBox() {
        try {
            List<User> users = authService.getAllUsers();
            
            // Filter users based on current user's role
            String currentUserRole = currentUser.getRole().toString();
            if ("PATIENT".equals(currentUserRole)) {
                // Patients can only see doctors and admins
                users.removeIf(user -> !("DOCTOR".equals(user.getRole().toString()) || 
                                         "ADMIN".equals(user.getRole().toString())));
            } else if ("DOCTOR".equals(currentUserRole) || "ADMIN".equals(currentUserRole)) {
                // Doctors and admins can see everyone except themselves
                users.removeIf(user -> user.getId() == currentUser.getId());
            }

            if (users.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "No other users found to chat with.");
                return;
            }

            recipientComboBox.setItems(FXCollections.observableArrayList(users));
            recipientComboBox.setConverter(new StringConverter<User>() {
                @Override
                public String toString(User user) {
                    return (user != null) ? user.getUsername() + " (" + user.getRole() + ")" : "";
                }

                @Override
                public User fromString(String string) {
                    return null;
                }
            });

            recipientComboBox.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        loadChatHistory(newValue);
                    }
                }
            );

            if (!users.isEmpty()) {
                recipientComboBox.getSelectionModel().selectFirst();
                loadChatHistory(recipientComboBox.getValue());
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error loading users", e);
            showAlert(Alert.AlertType.ERROR, "Failed to load users.");
        }
    }

    private void setupMessageListView() {
        messageListView.setItems(messages);
        messageListView.setCellFactory(param -> new ListCell<ChatMessage>() {
            private final Label messageLabel = new Label();
            private final Label timestampLabel = new Label();
            private final VBox messageBox = new VBox(messageLabel, timestampLabel);
            private final HBox cellLayout = new HBox(messageBox);
            
            {
                // Style the timestamp label
                timestampLabel.getStyleClass().add("message-timestamp");
                
                // Set HBox properties
                cellLayout.setSpacing(10);
            }
            
            @Override
            protected void updateItem(ChatMessage message, boolean empty) {
                super.updateItem(message, empty);
                
                if (empty || message == null) {
                    setText(null);
                    setGraphic(null);
                    getStyleClass().removeAll("sent-message", "received-message", "system-message");
                } else {
                    // Set message content
                    messageLabel.setText(formatMessage(message));
                    
                    // Set timestamp
                    timestampLabel.setText(message.getTimestamp().format(DateTimeFormatter.ofPattern("HH:mm")));
                    
                    // Set alignment based on message type
                    if (message.isSystemMessage()) {
                        cellLayout.setAlignment(javafx.geometry.Pos.CENTER);
                        getStyleClass().add("system-message");
                    } else if (message.getSenderId() == currentUser.getId()) {
                        cellLayout.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
                        getStyleClass().add("sent-message");
                    } else {
                        cellLayout.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                        getStyleClass().add("received-message");
                    }
                    
                    setGraphic(cellLayout);
                }
            }
        });
    }

    private String formatMessage(ChatMessage message) {
        if (message.isSystemMessage()) {
            return message.getMessage();
        }
        
        if (message.getSenderId() == currentUser.getId()) {
            return message.getMessage();
        } else {
            // Get sender name if available
            String senderName = "User " + message.getSenderId();
            for (User user : recipientComboBox.getItems()) {
                if (user.getId() == message.getSenderId()) {
                    senderName = user.getUsername();
                    break;
                }
            }
            return senderName + ": " + message.getMessage();
        }
    }

    @FXML
    private void handleSendMessage() {
        User recipient = recipientComboBox.getValue();
        String messageText = messageField.getText().trim();

        if (recipient == null || messageText.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Select a recipient and enter a message.");
            return;
        }

        // Check if WebSocket is connected
        if (webSocketClient == null || !webSocketClient.isConnected()) {
            showAlert(Alert.AlertType.WARNING, "Not connected to chat server. Trying to reconnect...");
            setupWebSocketConnection();
            return;
        }

        ChatMessage newMessage = new ChatMessage(currentUser.getId(), recipient.getId(), messageText);

        // Send via WebSocket
        webSocketClient.sendMessage(newMessage);
        
        // Also add to the local message list
        messages.add(newMessage);
        messageListView.scrollTo(messages.size() - 1);
        
        messageField.clear();
    }

    private void loadChatHistory(User recipient) {
        try {
            List<ChatMessage> chatHistory = chatService.getChatHistory(currentUser.getId(), recipient.getId());

            Platform.runLater(() -> {
                messages.clear();
                messages.addAll(chatHistory);
                messageListView.refresh();
                if (!messages.isEmpty()) {
                    messageListView.scrollTo(messages.size() - 1);
                }
            });

            // Mark messages as read
            chatHistory.stream()
                .filter(msg -> msg.getReceiverId() == currentUser.getId() && !msg.isRead())
                .forEach(msg -> chatService.markMessageAsRead(msg.getChatId()));
                
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error loading chat history", e);
        }
    }

    private void showAlert(Alert.AlertType alertType, String message) {
        Platform.runLater(() -> AlertHelper.showWarningAlert(alertType.toString(), message));
    }

    public void cleanup() {
        if (webSocketClient != null) {
            webSocketClient.disconnect();
        }
    }
}