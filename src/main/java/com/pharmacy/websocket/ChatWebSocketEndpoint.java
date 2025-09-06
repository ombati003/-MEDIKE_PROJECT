package com.pharmacy.websocket;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.websocket.CloseReason;
import jakarta.websocket.EncodeException;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;

import com.pharmacy.model.ChatMessage;
import com.pharmacy.model.User;
import com.pharmacy.service.ChatService;
import com.pharmacy.util.SessionManager;

@ServerEndpoint(value = "/chat/{userId}", decoders = { ChatMessageDecoder.class }, encoders = {
        ChatMessageEncoder.class })
public class ChatWebSocketEndpoint {

    private static final Logger LOGGER = Logger.getLogger(ChatWebSocketEndpoint.class.getName());

    // Map of active sessions (userId -> WebSocket Session)
    private static final Map<Integer, Session> sessions = Collections.synchronizedMap(new HashMap<>());

    // Chat service for database operations
    private final ChatService chatService = new ChatService();

    @OnOpen
    public void onOpen(Session session, @PathParam("userId") String userIdStr) {
        try {
            int userId = Integer.parseInt(userIdStr);

            // Store session
            sessions.put(userId, session);
            LOGGER.info("WebSocket connection opened for user: " + userId);

            // Send welcome message
            sendSystemMessage(session, "Connected to chat server");
        } catch (NumberFormatException e) {
            LOGGER.log(Level.SEVERE, "Invalid user ID: " + userIdStr, e);
            try {
                session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Invalid user ID"));
            } catch (IOException ex) {
                LOGGER.log(Level.SEVERE, "Error closing WebSocket session", ex);
            }
        }
    }

    @OnMessage
    public void onMessage(Session session, ChatMessage message) {
        int senderId = message.getSenderId();
        int receiverId = message.getReceiverId();

        // Validate sender has permission to message receiver
        if (!canSendMessage(senderId, receiverId)) {
            sendSystemMessage(session, "You don't have permission to message this user");
            return;
        }

        try {
            // Store message in database
            boolean stored = chatService.sendMessage(message);

            if (!stored) {
                sendSystemMessage(session, "Failed to send message");
                return;
            }

            // If receiver is online, send them the message right away
            Session receiverSession = sessions.get(receiverId);
            if (receiverSession != null && receiverSession.isOpen()) {
                receiverSession.getBasicRemote().sendObject(message);
            }

        } catch (IOException | EncodeException e) {
            LOGGER.log(Level.SEVERE, "Error processing message", e);
            sendSystemMessage(session, "Error sending message");
        }
    }

    @OnClose
    public void onClose(Session session, @PathParam("userId") String userIdStr) {
        try {
            int userId = Integer.parseInt(userIdStr);
            sessions.remove(userId);
            LOGGER.info("WebSocket connection closed for user: " + userId);
        } catch (NumberFormatException e) {
            LOGGER.log(Level.SEVERE, "Invalid user ID on close: " + userIdStr, e);
        }
    }

    @OnError
    public void onError(Session session, Throwable throwable) {
        LOGGER.log(Level.SEVERE, "WebSocket error", throwable);
    }

    // Helper method to send system message to a user
    private void sendSystemMessage(Session session, String message) {
        try {
            ChatMessage systemMsg = new ChatMessage(message);
            session.getBasicRemote().sendObject(systemMsg);
        } catch (IOException | EncodeException e) {
            LOGGER.log(Level.SEVERE, "Failed to send system message", e);
        }
    }

    // Check if sender can message receiver based on roles
    private boolean canSendMessage(int senderId, int receiverId) {
        User sender = SessionManager.getUserById(senderId);
        User receiver = SessionManager.getUserById(receiverId);

        if (sender == null || receiver == null) {
            return false;
        }

        User.Role senderRole = sender.getRole();
        User.Role receiverRole = receiver.getRole();

        // Implement role-based permission logic
        switch (senderRole) {
        case ADMIN:
            // Admin can message anyone
            return true;
        case DOCTOR:
            // Doctors can message other doctors, admins, and patients
            return true;
        case PATIENT:
            // Patients can only message their doctors and admins
            return receiverRole == User.Role.DOCTOR || receiverRole == User.Role.ADMIN;
        default:
            return false;
        }
    }

    /**
     * Broadcast a message to all connected users
     * 
     * @param message Message to broadcast
     */
    public static void broadcastMessage(ChatMessage message) {
        sessions.values().forEach(session -> {
            try {
                session.getBasicRemote().sendObject(message);
            } catch (IOException | EncodeException e) {
                LOGGER.log(Level.SEVERE, "Error broadcasting message", e);
            }
        });
    }
}