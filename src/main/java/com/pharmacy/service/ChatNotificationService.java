package com.pharmacy.service;

import com.pharmacy.model.ChatMessage;
import javafx.application.Platform;
import javafx.scene.control.Alert;

import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

public class ChatNotificationService {
    private final ChatService chatService;
    private final Timer notificationTimer;
    private final int currentUserId;

    public ChatNotificationService(int userId) {
        this.chatService = new ChatService();
        this.currentUserId = userId;
        this.notificationTimer = new Timer(true);
        startNotificationService();
    }

    private void startNotificationService() {
        notificationTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                checkForNewMessages();
            }
        }, 0, 10000); // Check every 10 seconds
    }

    private void checkForNewMessages() {
        List<ChatMessage> unreadMessages = chatService.getUnreadMessages(currentUserId);
        if (!unreadMessages.isEmpty()) {
            Platform.runLater(() -> showNotification(unreadMessages.size()));
        }
    }

    private void showNotification(int messageCount) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("New Messages");
        alert.setHeaderText(null);
        alert.setContentText("You have " + messageCount + " new message(s)");
        alert.show();
    }

    public void cleanup() {
        if (notificationTimer != null) {
            notificationTimer.cancel();
        }
    }
}