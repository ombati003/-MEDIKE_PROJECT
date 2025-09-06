package com.pharmacy.dao;

import com.pharmacy.model.ChatMessage;
import com.pharmacy.util.DbConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ChatDAOImpl implements ChatDAO {
    
    @Override
    public boolean saveMessage(ChatMessage message) {
        String sql = "INSERT INTO chat_logs (sender_id, receiver_id, message) VALUES (?, ?, ?)";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, message.getSenderId());
            pstmt.setInt(2, message.getReceiverId());
            pstmt.setString(3, message.getMessage());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        message.setChatId(rs.getInt(1));
                        return true;
                    }
                }
            }
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<ChatMessage> getMessagesBetweenUsers(int user1Id, int user2Id) {
        List<ChatMessage> messages = new ArrayList<>();
        String sql = "SELECT c.*, " +
                    "u1.username as sender_name, " +
                    "u2.username as receiver_name " +
                    "FROM chat_logs c " +
                    "JOIN users u1 ON c.sender_id = u1.id " +
                    "JOIN users u2 ON c.receiver_id = u2.id " +
                    "WHERE (sender_id = ? AND receiver_id = ?) " +
                    "OR (sender_id = ? AND receiver_id = ?) " +
                    "ORDER BY timestamp ASC";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, user1Id);
            pstmt.setInt(2, user2Id);
            pstmt.setInt(3, user2Id);
            pstmt.setInt(4, user1Id);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                messages.add(extractChatMessageFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return messages;
    }

    @Override
    public List<ChatMessage> getUnreadMessages(int userId) {
        List<ChatMessage> messages = new ArrayList<>();
        String sql = "SELECT c.*, " +
                    "u1.username as sender_name, " +
                    "u2.username as receiver_name " +
                    "FROM chat_logs c " +
                    "JOIN users u1 ON c.sender_id = u1.id " +
                    "JOIN users u2 ON c.receiver_id = u2.id " +
                    "WHERE receiver_id = ? AND is_read = false " +
                    "ORDER BY timestamp ASC";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                messages.add(extractChatMessageFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return messages;
    }

    @Override
    public boolean markMessageAsRead(int messageId) {
        String sql = "UPDATE chat_logs SET is_read = true WHERE chat_id = ?";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, messageId);
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<ChatMessage> getUserChatHistory(int userId) {
        List<ChatMessage> messages = new ArrayList<>();
        String sql = "SELECT c.*, " +
                    "u1.username as sender_name, " +
                    "u2.username as receiver_name " +
                    "FROM chat_logs c " +
                    "JOIN users u1 ON c.sender_id = u1.id " +
                    "JOIN users u2 ON c.receiver_id = u2.id " +
                    "WHERE sender_id = ? OR receiver_id = ? " +
                    "ORDER BY timestamp DESC";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, userId);
            pstmt.setInt(2, userId);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                messages.add(extractChatMessageFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return messages;
    }

    @Override
    public boolean deleteMessage(int messageId) {
        String sql = "DELETE FROM chat_logs WHERE chat_id = ?";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, messageId);
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public ChatMessage getMessageById(int messageId) {
        String sql = "SELECT c.*, " +
                    "u1.username as sender_name, " +
                    "u2.username as receiver_name " +
                    "FROM chat_logs c " +
                    "JOIN users u1 ON c.sender_id = u1.id " +
                    "JOIN users u2 ON c.receiver_id = u2.id " +
                    "WHERE chat_id = ?";
        
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, messageId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return extractChatMessageFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private ChatMessage extractChatMessageFromResultSet(ResultSet rs) throws SQLException {
        ChatMessage message = new ChatMessage();
        message.setChatId(rs.getInt("chat_id"));
        message.setSenderId(rs.getInt("sender_id"));
        message.setReceiverId(rs.getInt("receiver_id"));
        message.setMessage(rs.getString("message"));
        message.setTimestamp(rs.getTimestamp("timestamp").toLocalDateTime());
        message.setRead(rs.getBoolean("is_read"));
        message.setSenderName(rs.getString("sender_name"));
        message.setReceiverName(rs.getString("receiver_name"));
        return message;
    }
}