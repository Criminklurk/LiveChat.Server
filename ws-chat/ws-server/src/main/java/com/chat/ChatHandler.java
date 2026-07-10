package com.chat;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.time.Instant;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
public class ChatHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(ChatHandler.class);

    private final Set<WebSocketSession> sessions = new CopyOnWriteArraySet<>();
    private final ObjectMapper mapper = new ObjectMapper();

    private final Counter messagesReceived;
    private final Counter messagesBroadcast;
    private final Tracer tracer;

    public ChatHandler(MeterRegistry registry, Tracer tracer) {
        this.tracer = tracer;

        this.messagesReceived = Counter.builder("ws.messages.received")
                .description("Total de mensajes recibidos del cliente")
                .register(registry);

        this.messagesBroadcast = Counter.builder("ws.messages.broadcast")
                .description("Total de mensajes enviados a clientes")
                .register(registry);

        Gauge.builder("ws.sessions.active", sessions, Set::size)
                .description("Sesiones WebSocket activas en este momento")
                .register(registry);
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
        log.info("WS_CONNECTED - session_id: {}, active_sessions: {}",
                session.getId(), sessions.size());
        broadcast(new ChatMessage("system", "Un usuario se conectó", sessions.size()));
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        Span span = tracer.nextSpan()
                .name("ws.handle-message")
                .tag("session.id", session.getId())
                .start();

        try (Tracer.SpanInScope scope = tracer.withSpan(span)) {
            messagesReceived.increment();

            ChatMessage incoming = mapper.readValue(message.getPayload(), ChatMessage.class);

            span.tag("chat.username", incoming.getUsername());
            span.tag("chat.text_length", String.valueOf(incoming.getText().length()));
            span.tag("chat.active_users", String.valueOf(sessions.size()));

            log.info("WS_MESSAGE - username: {}, message_length: {}, active_sessions: {}",
                    incoming.getUsername(), incoming.getText().length(), sessions.size());

            ChatMessage outgoing = new ChatMessage();
            outgoing.setType("message");
            outgoing.setUsername(incoming.getUsername());
            outgoing.setText(incoming.getText());
            outgoing.setTimestamp(Instant.now().toString());

            broadcast(outgoing);

        } catch (Exception e) {
            span.error(e);
            log.error("Error procesando mensaje: {}", e.getMessage());
        } finally {
            span.end();
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session);
        log.info("WS_DISCONNECTED - session_id: {}, close_status: {}, active_sessions: {}",
                session.getId(), status.getCode(), sessions.size());
        broadcast(new ChatMessage("system", "Un usuario se desconectó", sessions.size()));
    }

    private void broadcast(ChatMessage msg) throws Exception {
        String json = mapper.writeValueAsString(msg);
        TextMessage frame = new TextMessage(json);

        for (WebSocketSession s : sessions) {
            if (s.isOpen()) {
                synchronized (s) {
                    s.sendMessage(frame);
                    messagesBroadcast.increment();
                }
            }
        }
    }
}