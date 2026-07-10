package com.chat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class WsServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(WsServerApplication.class, args);
        System.out.println("🚀 Servidor WebSocket corriendo en ws://localhost:8080/chat");
    }
}