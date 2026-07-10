# 🌿 ChatRT - Chat en Tiempo Real
---

## 📦 Requisitos

- Java 17+
- Maven 3.8+
- Node.js 18+
- Docker (opcional)

---

## 🖥️ Servidor

```bash
cd ws-chat/ws-server
mvn spring-boot:run
```

## 🎨 Cliente

```bash
cd DOSW-2026-ChatRT-Client-JoseGarcia
npm install
npm run dev
```

##  Chat

![alt text](ws-chat/ws-server/src/main/resources/Assets/Chat1.png)

![alt text](ws-chat/ws-server/src/main/resources/Assets/Chat2.png)

## 📊 Observabilidad


| Herramienta | URL | Credenciales |
|-------------|-----|--------------|
| Grafana | http://localhost:3000 | admin/admin |
| Prometheus | http://localhost:9090 | - |
| Zipkin | http://localhost:9411 | - |
| Kibana | http://localhost:5601 | - |

### Métricas

![alt text](ws-chat/ws-server/src/main/resources/Assets/Metricas.png)

- `ws_sessions_active` → Usuarios conectados
- `ws_messages_received_total` → Mensajes recibidos
- `ws_messages_broadcast_total` → Mensajes enviados



---

## 📁 Estructura

```
servidor/
└── ws-server/
    ├── src/main/java/com/chat/
    │   ├── WsServerApplication.java
    │   ├── ChatHandler.java
    │   ├── ChatMessage.java
    │   └── WebSocketConfig.java
    ├── src/main/resources/
    │   ├── application.properties
    │   └── logback-spring.xml
    ├── pom.xml
    ├── docker-compose.yml
    ├── prometheus.yml
    └── logstash.conf

cliente/
└── src/
    ├── App.jsx
    ├── Chat.jsx
    ├── Chat.css
    ├── useWebSocket.js
    ├── index.css
    └── main.jsx
```

---

## 👨‍💻 Autores

- Jose Garcia
