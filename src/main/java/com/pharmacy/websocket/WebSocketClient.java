package com.pharmacy.websocket;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.websocket.ClientEndpoint;
import jakarta.websocket.CloseReason;
import jakarta.websocket.ContainerProvider;
import jakarta.websocket.DeploymentException;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.WebSocketContainer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.pharmacy.model.ChatMessage;
import com.pharmacy.util.LocalDateTimeAdapter;
import com.pharmacy.util.SessionManager;

/**
 * A simplified WebSocket client using the standard JSR 356 API
 */
@ClientEndpoint
public class WebSocketClient {
    
    private static final Logger LOGGER = Logger.getLogger(WebSocketClient.class.getName());
    private static final Gson gson = new GsonBuilder()
        .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
        .create();
    
    private Session session;
    private final Consumer<ChatMessage> messageHandler;
    private final Consumer<String> statusHandler;
    
    /**
     * Create a new WebSocket client
     * @param messageHandler Handler for incoming messages
     * @param statusHandler Handler for connection status updates
     */
    public WebSocketClient(Consumer<ChatMessage> messageHandler, Consumer<String> statusHandler) {
        this.messageHandler = messageHandler;
        this.statusHandler = statusHandler;
    }
    
    /**
     * Connect to the WebSocket server
     * @param serverUri Server URI to connect to
     */
    public void connect(String serverUri) {
        try {
            // Get current user ID
            int userId = SessionManager.getCurrentUser().getId();
            
            // Create full URI with user ID
            String fullUri = serverUri + "/" + userId;
            LOGGER.info("Connecting to WebSocket server at: " + fullUri);
            
            // Create WebSocket container
            WebSocketContainer container = ContainerProvider.getWebSocketContainer();
            
            // Connect to server
            session = container.connectToServer(this, new URI(fullUri));
            
            LOGGER.info("Successfully connected to WebSocket server");
        } catch (DeploymentException | IOException | URISyntaxException e) {
            LOGGER.log(Level.SEVERE, "Error connecting to WebSocket server", e);
            statusHandler.accept("Connection failed: " + e.getMessage());
        }
    }
    
    /**
     * Disconnect from the WebSocket server
     */
    public void disconnect() {
        if (session != null && session.isOpen()) {
            try {
                session.close();
            } catch (IOException e) {
                LOGGER.log(Level.WARNING, "Error closing WebSocket session", e);
            }
        }
    }
    
    /**
     * Send a message to the server
     * @param message Message to send
     */
    public void sendMessage(ChatMessage message) {
        if (session != null && session.isOpen()) {
            try {
                session.getBasicRemote().sendText(gson.toJson(message));
            } catch (IOException e) {
                LOGGER.log(Level.SEVERE, "Error sending message", e);
                statusHandler.accept("Failed to send message: " + e.getMessage());
            }
        } else {
            statusHandler.accept("Not connected to server");
        }
    }
    
    /**
     * Check if the client is connected to the server
     * @return true if connected, false otherwise
     */
    public boolean isConnected() {
        return session != null && session.isOpen();
    }
    
    @OnOpen
    public void onOpen(Session session) {
        LOGGER.info("WebSocket connection opened");
        statusHandler.accept("Connected to server");
    }
    
    @OnMessage
    public void onMessage(String message) {
        try {
            ChatMessage chatMessage = gson.fromJson(message, ChatMessage.class);
            messageHandler.accept(chatMessage);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Error parsing message: " + message, e);
        }
    }
    
    @OnClose
    public void onClose(Session session, CloseReason reason) {
        LOGGER.info("WebSocket connection closed: " + reason.getReasonPhrase());
        statusHandler.accept("Disconnected: " + reason.getReasonPhrase());
    }
    
    @OnError
    public void onError(Session session, Throwable throwable) {
        LOGGER.log(Level.SEVERE, "WebSocket error", throwable);
        statusHandler.accept("Error: " + throwable.getMessage());
    }
}