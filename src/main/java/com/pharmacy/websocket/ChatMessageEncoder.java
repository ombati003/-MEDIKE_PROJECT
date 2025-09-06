package com.pharmacy.websocket;

import jakarta.websocket.EncodeException;
import jakarta.websocket.Encoder;
import jakarta.websocket.EndpointConfig;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.pharmacy.model.ChatMessage;
import com.pharmacy.util.LocalDateTimeAdapter;

import java.time.LocalDateTime;

/**
 * Encoder to convert ChatMessage objects to JSON strings
 */
public class ChatMessageEncoder implements Encoder.Text<ChatMessage> {
    
    private static final Gson gson = new GsonBuilder()
        .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
        .create();
    
    @Override
    public String encode(ChatMessage message) throws EncodeException {
        return gson.toJson(message);
    }
    
    @Override
    public void init(EndpointConfig config) {
        // No initialization needed
    }
    
    @Override
    public void destroy() {
        // No cleanup needed
    }
}