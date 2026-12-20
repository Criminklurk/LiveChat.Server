<p align="center">
  <img src="docs/banner.svg" alt="LiveChat.Server" width="100%">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-E5383B?style=flat-square&labelColor=010409&logo=openjdk&logoColor=C9D1D9" alt="Java 17">
  <img src="https://img.shields.io/badge/Spring_Boot-3.2-E5383B?style=flat-square&labelColor=010409&logo=springboot&logoColor=C9D1D9" alt="Spring Boot 3.2">
  <img src="https://img.shields.io/badge/WebSocket-real_time-E5383B?style=flat-square&labelColor=010409" alt="WebSocket">
  <img src="https://img.shields.io/badge/Prometheus-métricas-E5383B?style=flat-square&labelColor=010409&logo=prometheus&logoColor=C9D1D9" alt="Prometheus">
  <img src="https://img.shields.io/badge/ELK-logs-E5383B?style=flat-square&labelColor=010409&logo=elasticstack&logoColor=C9D1D9" alt="ELK">
</p>

<p align="center">
  <a href="#español">Español</a> · <a href="#english">English</a>
</p>

---

<a id="español"></a>

## Español

### Sobre el proyecto

Servidor de chat en tiempo real con **WebSocket**, pensado para practicar observabilidad: cada mensaje queda medido, trazado y registrado. El cliente web está en [LiveChat.Client](https://github.com/Criminklurk/LiveChat.Client). Proyecto de la materia *Desarrollo y Operaciones de Software (DOSW)*, 2026.

- **Chat en tiempo real**: los mensajes se reenvían al instante a todos los conectados.
- **Contador de usuarios** conectados y aviso cuando alguien entra o sale.
- **Métricas** con Micrometer y Prometheus: sesiones activas, mensajes recibidos y mensajes enviados.
- **Trazas distribuidas** con Zipkin: cada mensaje genera un span.
- **Logs estructurados** en JSON enviados a Elasticsearch con Logstash y consultables en Kibana.
- **Dashboards** en Grafana.
- Toda la observabilidad se levanta con **Docker Compose**.

### Capturas

| Chat | Varios usuarios |
| --- | --- |
| ![Chat](docs/images/chat-1.png) | ![Varios usuarios](docs/images/chat-2.png) |

### Stack

| Capa | Tecnología |
| --- | --- |
| Servidor | Java 17 · Spring Boot 3.2 · Spring WebSocket |
| Métricas | Micrometer · Prometheus · Grafana |
| Trazas | Micrometer Tracing (Brave) · Zipkin |
| Logs | Logback + logstash-logback-encoder · Logstash · Elasticsearch · Kibana |
| Infraestructura | Docker Compose |

### Arquitectura

```mermaid
flowchart LR
    C[Clientes<br/>LiveChat.Client] <-->|ws://:8080/chat| S[Spring Boot<br/>ChatHandler]
    S -->|/actuator/prometheus| P[Prometheus]
    P --> G[Grafana]
    S -->|spans| Z[Zipkin]
    S -->|logs JSON| L[Logstash]
    L --> E[(Elasticsearch)]
    E --> K[Kibana]
```

| Métrica | Qué mide |
| --- | --- |
| `ws_sessions_active` | Usuarios conectados en este momento |
| `ws_messages_received_total` | Mensajes recibidos de los clientes |
| `ws_messages_broadcast_total` | Mensajes enviados a los clientes |

### Cómo ejecutarlo

Requisitos: Java 17, Maven y Docker.

```sh
git clone https://github.com/Criminklurk/LiveChat.Server.git
cd LiveChat.Server/ws-chat/ws-server
docker compose up -d        # Prometheus, Grafana, Zipkin y ELK
mvn spring-boot:run         # servidor en ws://localhost:8080/chat
```

| Herramienta | Dirección |
| --- | --- |
| Grafana | http://localhost:3000 |
| Prometheus | http://localhost:9090 |
| Zipkin | http://localhost:9411 |
| Kibana | http://localhost:5601 |

<p align="right"><a href="#español">↑ Arriba</a></p>

---

<a id="english"></a>

## English

### About

Real-time chat server over **WebSocket**, built to practice observability: every message is measured, traced and logged. The web client lives in [LiveChat.Client](https://github.com/Criminklurk/LiveChat.Client). Built for the *Software Development and Operations (DOSW)* course, 2026.

- **Real-time chat**: messages are broadcast instantly to everyone connected.
- **Online user counter** and a notice when someone joins or leaves.
- **Metrics** with Micrometer and Prometheus: active sessions, messages received and messages sent.
- **Distributed tracing** with Zipkin: every message creates a span.
- **Structured JSON logs** shipped to Elasticsearch through Logstash and searchable in Kibana.
- **Dashboards** in Grafana.
- The whole observability stack starts with **Docker Compose**.

### Screenshots

| Chat | Several users |
| --- | --- |
| ![Chat](docs/images/chat-1.png) | ![Several users](docs/images/chat-2.png) |

### Stack

| Layer | Technology |
| --- | --- |
| Server | Java 17 · Spring Boot 3.2 · Spring WebSocket |
| Metrics | Micrometer · Prometheus · Grafana |
| Tracing | Micrometer Tracing (Brave) · Zipkin |
| Logs | Logback + logstash-logback-encoder · Logstash · Elasticsearch · Kibana |
| Infrastructure | Docker Compose |

### Architecture

```mermaid
flowchart LR
    C[Clients<br/>LiveChat.Client] <-->|ws://:8080/chat| S[Spring Boot<br/>ChatHandler]
    S -->|/actuator/prometheus| P[Prometheus]
    P --> G[Grafana]
    S -->|spans| Z[Zipkin]
    S -->|JSON logs| L[Logstash]
    L --> E[(Elasticsearch)]
    E --> K[Kibana]
```

| Metric | What it measures |
| --- | --- |
| `ws_sessions_active` | Users connected right now |
| `ws_messages_received_total` | Messages received from clients |
| `ws_messages_broadcast_total` | Messages sent to clients |

### Run locally

Requires Java 17, Maven and Docker.

```sh
git clone https://github.com/Criminklurk/LiveChat.Server.git
cd LiveChat.Server/ws-chat/ws-server
docker compose up -d        # Prometheus, Grafana, Zipkin and ELK
mvn spring-boot:run         # server at ws://localhost:8080/chat
```

| Tool | Address |
| --- | --- |
| Grafana | http://localhost:3000 |
| Prometheus | http://localhost:9090 |
| Zipkin | http://localhost:9411 |
| Kibana | http://localhost:5601 |

<p align="right"><a href="#english">↑ Top</a></p>
