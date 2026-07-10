package com.chat;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.time.Instant;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
public class ChatHandler extends TextWebSocketHandler {

    private final Set<WebSocketSession> sessions = new CopyOnWriteArraySet<>();
    private final ObjectMapper mapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
        System.out.println("🟢 Conectado: " + session.getId() + " | Total: " + sessions.size());
        broadcast(new ChatMessage("system", "Un usuario se conectó", sessions.size()));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        ChatMessage incoming = mapper.readValue(message.getPayload(), ChatMessage.class);
        System.out.println("💬 [" + incoming.getUsername() + "] " + incoming.getText());

        ChatMessage outgoing = new ChatMessage();
        outgoing.setType("message");
        outgoing.setUsername(incoming.getUsername());
        outgoing.setText(incoming.getText());
        outgoing.setTimestamp(Instant.now().toString());
        broadcast(outgoing);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
        System.out.println("🔴 Desconectado: " + session.getId() + " | Total: " + sessions.size());
        broadcast(new ChatMessage("system", "Un usuario se desconectó", sessions.size()));
    }

    private void broadcast(ChatMessage msg) {
        try {
            String json = mapper.writeValueAsString(msg);
            for (WebSocketSession s : sessions) {
                if (s.isOpen()) {
                    synchronized (s) {
                        s.sendMessage(new TextMessage(json));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Error en broadcast: " + e.getMessage());
        }
    }
}