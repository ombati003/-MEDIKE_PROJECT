package com.pharmacy.model;

import java.time.LocalDateTime;

public class ChatMessage {
    private int chatId;
    private int senderId;
    private int receiverId;
    private String message;
    private LocalDateTime timestamp;
    private boolean isRead;
    private boolean isSystemMessage;
    private String senderName;
    private String receiverName;
    
    // Default constructor
    public ChatMessage() {
        this.timestamp = LocalDateTime.now();
        this.isRead = false;
        this.isSystemMessage = false;
    }
    
    // Constructor for user messages
    public ChatMessage(int senderId, int receiverId, String message) {
        this();
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.message = message;
    }
    
    // Constructor for system messages
    public ChatMessage(String systemMessage) {
        this();
        this.senderId = 0; // System sender ID
        this.message = systemMessage;
        this.isSystemMessage = true;
    }

    // Getters and setters
    public int getChatId() {
        return chatId;
    }

    public void setChatId(int chatId) {
        this.chatId = chatId;
    }

    public int getSenderId() {
        return senderId;
    }

    public void setSenderId(int senderId) {
        this.senderId = senderId;
    }

    public int getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(int receiverId) {
        this.receiverId = receiverId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean isRead) {
        this.isRead = isRead;
    }
    
    public boolean isSystemMessage() {
        return isSystemMessage;
    }
    
    public void setSystemMessage(boolean isSystemMessage) {
        this.isSystemMessage = isSystemMessage;
    }
    
    public String getSenderName() {
        return senderName;
    }
    
    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }
    
    public String getReceiverName() {
        return receiverName;
    }
    
    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }
    
    @Override
    public String toString() {
        if (isSystemMessage) {
            return "[SYSTEM] " + message;
        } else {
            return "Message from " + (senderName != null ? senderName : senderId) + 
                   " to " + (receiverName != null ? receiverName : receiverId) + 
                   ": " + message;
        }
    }
}