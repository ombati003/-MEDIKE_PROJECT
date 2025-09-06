package com.pharmacy.service;

import com.pharmacy.dao.ChatDAO;
import com.pharmacy.dao.ChatDAOImpl;
import com.pharmacy.model.ChatMessage;
import java.util.List;

public class ChatService {
    private final ChatDAO chatDAO;

    public ChatService() {
        this.chatDAO = new ChatDAOImpl();
    }

    public boolean sendMessage(ChatMessage message) {
        return chatDAO.saveMessage(message);
    }

    public List<ChatMessage> getChatHistory(int user1Id, int user2Id) {
        return chatDAO.getMessagesBetweenUsers(user1Id, user2Id);
    }

    public List<ChatMessage> getUnreadMessages(int userId) {
        return chatDAO.getUnreadMessages(userId);
    }

    public boolean markMessageAsRead(int messageId) {
        return chatDAO.markMessageAsRead(messageId);
    }

    public List<ChatMessage> getUserChatHistory(int userId) {
        return chatDAO.getUserChatHistory(userId);
    }

    public boolean deleteMessage(int messageId) {
        return chatDAO.deleteMessage(messageId);
    }
}