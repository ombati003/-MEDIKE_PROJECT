package com.pharmacy.dao;

import com.pharmacy.model.ChatMessage;
import java.util.List;

public interface ChatDAO {
    // Create new chat message
    boolean saveMessage(ChatMessage message);
    
    // Get all messages between two users
    List<ChatMessage> getMessagesBetweenUsers(int user1Id, int user2Id);
    
    // Get all unread messages for a user
    List<ChatMessage> getUnreadMessages(int userId);
    
    // Mark message as read
    boolean markMessageAsRead(int messageId);
    
    // Get chat history for a user
    List<ChatMessage> getUserChatHistory(int userId);
    
    // Delete a message
    boolean deleteMessage(int messageId);
    
    // Get message by ID
    ChatMessage getMessageById(int messageId);
}