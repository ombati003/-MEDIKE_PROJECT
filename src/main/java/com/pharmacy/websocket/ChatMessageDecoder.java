package com.pharmacy.websocket;

import jakarta.websocket.DecodeException;
import jakarta.websocket.Decoder;
import jakarta.websocket.EndpointConfig;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.pharmacy.model.ChatMessage;
import com.pharmacy.util.LocalDateTimeAdapter;

import java.time.LocalDateTime;

/**
 * Decoder to convert JSON strings to ChatMessage objects
 */
public class ChatMessageDecoder implements Decoder.Text<ChatMessage> {
    
    private static final Gson gson = new GsonBuilder()
        .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
        .create();
    
    @Override
    public ChatMessage decode(String s) throws DecodeException {
        return gson.fromJson(s, ChatMessage.class);
    }
    
    @Override
    public boolean willDecode(String s) {
        return s != null && !s.isEmpty();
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