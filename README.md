# 💬 Real-Time Chat Application

A production-ready real-time chat application built with **Spring Boot**, **WebSockets (STOMP)**, **Redis**, and **PostgreSQL**. Supports live messaging, user presence tracking, and persistent message history.

---

## 🚀 Features

- **Real-Time Messaging** — Bidirectional communication using WebSockets with STOMP protocol
- **User Presence Tracking** — Online/offline status powered by Redis
- **Persistent Message History** — All messages stored in PostgreSQL for retrieval
- **JWT Authentication** — Secure token-based auth for WebSocket handshake and REST endpoints
- **Room / Channel Support** — Users can join and chat in multiple rooms
- **REST API** — Endpoints for fetching message history, user info, and room management

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| Framework | Spring Boot |
| Messaging | WebSocket + STOMP |
| Presence | Redis |
| Database | PostgreSQL |
| Auth | Spring Security + JWT |
| Migration | Flyway |
| API Docs | Springdoc OpenAPI (Swagger UI) |
| Testing | JUnit 5 + Mockito |
| Build | Gradle |
| CI/CD | GitHub Actions |

---

## 📁 Project Structure

```
src/
├── main/
│   ├── kotlin/com/example/chat/
│   │   ├── config/          # WebSocket, Security, Redis config
│   │   ├── controller/      # REST + WebSocket message controllers
│   │   ├── model/           # Entities: User, Message, Room
│   │   ├── repository/      # JPA repositories
│   │   ├── service/         # Business logic, presence service
│   │   ├── dto/             # Request/Response DTOs
│   │   └── security/        # JWT filter, token utilities
│   └── resources/
│       ├── db/migration/    # Flyway SQL scripts
│       └── application.yml
└── test/
    └── kotlin/com/example/chat/
        └── service/         # Unit tests
```

---

## ⚙️ Prerequisites

- Java 17+
- PostgreSQL 14+
- Redis 7+
- Gradle 8+

---

## 🔧 Setup & Running Locally

### 1. Clone the repository

```bash
git clone https://github.com/divyanshu-tyagi/realtime-chat-app.git
cd realtime-chat-app
```

### 2. Configure environment variables

Create a `.env` file or set the following in `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/chatdb
    username: your_db_user
    password: your_db_password
  data:
    redis:
      host: localhost
      port: 6379

jwt:
  secret: your_jwt_secret_key
  expiration: 86400000
```

### 3. Run PostgreSQL and Redis

```bash
# Using Docker
docker run -d -p 5432:5432 -e POSTGRES_DB=chatdb -e POSTGRES_USER=user -e POSTGRES_PASSWORD=pass postgres:14
docker run -d -p 6379:6379 redis:7
```

### 4. Build and run

```bash
./gradlew bootRun
```

The app starts on `http://localhost:8080`.

---

## 📡 WebSocket Usage

### Connect

```javascript
const socket = new SockJS('http://localhost:8080/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({ Authorization: 'Bearer <token>' }, () => {
  // Subscribe to a room
  stompClient.subscribe('/topic/room/general', (message) => {
    console.log(JSON.parse(message.body));
  });
});
```

### Send a Message

```javascript
stompClient.send('/app/chat.send', {}, JSON.stringify({
  roomId: 'general',
  content: 'Hello, World!'
}));
```

---

## 🔗 REST API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Login and get JWT token |
| GET | `/api/rooms` | List all chat rooms |
| POST | `/api/rooms` | Create a new room |
| GET | `/api/rooms/{roomId}/messages` | Fetch message history |
| GET | `/api/users/presence` | Get online users (Redis) |

Swagger UI available at: `http://localhost:8080/swagger-ui.html`

---

## 🐳 Docker

```bash
# Build image
docker build -t realtime-chat-app .

# Run with Docker Compose
docker-compose up -d
```

---

## 🧪 Running Tests

```bash
./gradlew test
```

Tests cover service layer logic using JUnit 5 and Mockito.

---

## 🔄 CI/CD

GitHub Actions workflow (`.github/workflows/ci.yml`) runs on every push:

- Compile and build with Gradle
- Run unit tests
- Build Docker image

---

## 📌 Key Design Decisions

- **STOMP over raw WebSocket** — Provides pub/sub semantics, message routing, and easier client-side integration
- **Redis for presence** — Fast TTL-based key expiry makes online/offline status efficient without polling
- **PostgreSQL for history** — Durable, queryable message storage with Flyway-managed schema migrations
- **JWT in WebSocket handshake** — Security filter validates the token during the HTTP upgrade request

---

## 👤 Author

**Divyanshu Tyagi**
- GitHub: [@divyanshu-tyagi](https://github.com/divyanshu-tyagi)
- LinkedIn: [divyanshutyagi04](https://linkedin.com/in/divyanshutyagi04)

---

## 📄 License

This project is licensed under the MIT License.