package com.pharmacy;

import com.pharmacy.websocket.WebSocketServer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.logging.Level;
import java.util.logging.Logger;

public class App extends Application {

    private static Scene scene;
    private static final Logger LOGGER = Logger.getLogger(App.class.getName());
    private static WebSocketServer webSocketServer;

    @Override
    public void start(Stage stage) throws IOException {
        // Start WebSocket server
        startWebSocketServer();

        scene = new Scene(loadFXML("login"), 1200, 800);
        scene.getStylesheets().add(getClass().getResource("/styles/main.css").toExternalForm());
        stage.setTitle("Medike Pharmacy System");
        stage.setScene(scene);
        stage.show();

        // Handle application close
        stage.setOnCloseRequest(event -> {
            stopWebSocketServer();
            Platform.exit();
        });
    }

    private void startWebSocketServer() {
        webSocketServer = new WebSocketServer();

        // Start server in separate thread
        new Thread(() -> {
            boolean started = webSocketServer.start();
            if (started) {
                LOGGER.info("WebSocket server started successfully");
            } else {
                LOGGER.log(Level.SEVERE, "Failed to start WebSocket server");
            }
        }).start();
    }

    private void stopWebSocketServer() {
        if (webSocketServer != null) {
            webSocketServer.stop();
            LOGGER.info("WebSocket server stopped");
        }
    }

    public static void setRoot(String fxml) throws IOException {
        URL resource = App.class.getResource("/fxml/" + fxml + ".fxml");
        if (resource == null) {
            System.out.println("ERROR: " + fxml + ".fxml not found!");
            return;
        }

        FXMLLoader fxmlLoader = new FXMLLoader(resource);
        Parent root = fxmlLoader.load();

        // Get current stage
        Stage stage = (Stage) scene.getWindow();
        scene.setRoot(root);
        stage.sizeToScene();
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/fxml/" + fxml + ".fxml"));
        return fxmlLoader.load();
    }

    @Override
    public void stop() {
        stopWebSocketServer();
    }

    public static void main(String[] args) {
        launch();
    }
}