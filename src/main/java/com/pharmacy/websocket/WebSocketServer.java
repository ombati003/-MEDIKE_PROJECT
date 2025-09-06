package com.pharmacy.websocket;

import java.util.logging.Level;
import java.util.logging.Logger;

import org.glassfish.tyrus.server.Server;

/**
 * Embedded WebSocket server for the pharmacy application. Starts a local
 * WebSocket server on the specified host and port.
 */
public class WebSocketServer {

    private static final Logger LOGGER = Logger.getLogger(WebSocketServer.class.getName());
    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 8025;
    private static final String CONTEXT_PATH = "/pharmacy";

    private Server server;
    private String host;
    private int port;

    public WebSocketServer() {
        this(DEFAULT_HOST, DEFAULT_PORT);
    }

    public WebSocketServer(String host, int port) {
        this.host = host;
        this.port = port;
    }

    /**
     * Start the WebSocket server
     * 
     * @return true if started successfully, false otherwise
     */
    public boolean start() {
        try {
            LOGGER.info("Starting WebSocket server on " + host + ":" + port);
            server = new Server(host, port, CONTEXT_PATH, null, ChatWebSocketEndpoint.class);
            server.start();
            LOGGER.info("WebSocket server started on ws://" + host + ":" + port + CONTEXT_PATH);
            return true;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error starting WebSocket server", e);
            return false;
        }
    }

    /**
     * Stop the WebSocket server
     */
    public void stop() {
        if (server != null) {
            server.stop();
            LOGGER.info("WebSocket server stopped");
        }
    }

    /**
     * Get the server URI
     * 
     * @return The WebSocket server URI
     */
    public String getServerUri() {
        return "ws://" + host + ":" + port + CONTEXT_PATH + "/chat";
    }
}