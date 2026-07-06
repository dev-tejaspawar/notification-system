# Notification System — Unified Backend Service

A centralized backend application that acts as a hub for all outbound communications, routing notifications to users through their preferred channels while strictly respecting opt-in preferences.

---

## Structural Approach

### Architecture Pattern: **Strategy Pattern**

The system uses the **Strategy Design Pattern** to handle multi-channel notification dispatch. Each channel (Email, SMS, Push, In-App) has its own strategy class implementing a common `ChannelStrategy` interface.

**Why Strategy Pattern?**
- Adding a new channel requires only a new class — no modification to existing code (Open/Closed Principle).
- Each channel's logic is encapsulated independently.
- The service dynamically resolves which strategy to use at runtime.

### Transaction Management

- `NotificationService.sendNotification()` runs in a parent `@Transactional` context.
- `NotificationHistoryService.saveHistory()` uses `@Transactional(propagation = REQUIRES_NEW)`.
- This ensures every channel dispatch — SUCCESS, FAILED, or SKIPPED — is permanently
  recorded in the audit log, independent of the parent transaction outcome.
- Even if one channel throws an exception and the parent transaction rolls back,
  all previously committed history records remain intact.

### Layered Architecture

```
Controller Layer  →  Handles HTTP requests and validation
Service Layer     →  Core business logic (routing, preferences check)
Repository Layer  →  Database access via Spring Data JPA
Entity Layer      →  Database table mappings
DTO Layer         →  Request/Response objects
```

---

## Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Language |
| Spring Boot 3.2.5 | Framework |
| Spring Data JPA | ORM / Database access |
| MySQL 8 | Production Database |
| Lombok | Boilerplate reduction |
| JUnit 5 + Mockito | Unit Testing |
| Maven | Build tool |

---

## Package Structure

```
com.notificationsystem
│
├── controller/
│   └── NotificationController.java        ← REST endpoint
│
├── service/
│   ├── NotificationService.java           ← Core routing logic
│   ├── NotificationHistoryService.java    ← Audit logging (REQUIRES_NEW)
│   └── channel/
│       ├── ChannelStrategy.java           ← Strategy Interface
│       ├── EmailChannelStrategy.java
│       ├── SmsChannelStrategy.java
│       ├── PushChannelStrategy.java
│       └── InAppChannelStrategy.java
│
├── repository/
│   ├── UserRepository.java
│   ├── UserPreferenceRepository.java
│   └── NotificationHistoryRepository.java
│
├── entity/
│   ├── User.java
│   ├── UserPreference.java
│   └── NotificationHistory.java
│
├── dto/
│   ├── request/
│   │   └── NotificationRequest.java
│   └── response/
│       ├── NotificationResponse.java
│       └── ChannelResult.java
│
├── enums/
│   ├── ChannelType.java                   ← EMAIL, SMS, PUSH, IN_APP
│   └── DeliveryStatus.java               ← SUCCESS, FAILED, SKIPPED
│
└── exception/
    ├── GlobalExceptionHandler.java
    └── UserNotFoundException.java
```

---

## Class Diagram

```mermaid
classDiagram
    class NotificationController {
        -NotificationService notificationService
        +sendNotification(NotificationRequest) ResponseEntity~NotificationResponse~
    }

    class NotificationService {
        -UserRepository userRepository
        -UserPreferenceRepository preferenceRepository
        -NotificationHistoryService historyService
        -Map~ChannelType, ChannelStrategy~ channelStrategies
        +sendNotification(NotificationRequest) NotificationResponse
        -processChannel(Long, ChannelType, String, String) ChannelResult
    }

    class NotificationHistoryService {
        -NotificationHistoryRepository historyRepository
        +saveHistory(Long, ChannelType, String, String, DeliveryStatus, String) void
    }

    class ChannelStrategy {
        <<interface>>
        +send(Long userId, String title, String body) boolean
        +getChannelType() ChannelType
    }

    class EmailChannelStrategy {
        +send(Long, String, String) boolean
        +getChannelType() ChannelType
    }

    class SmsChannelStrategy {
        +send(Long, String, String) boolean
        +getChannelType() ChannelType
    }

    class PushChannelStrategy {
        +send(Long, String, String) boolean
        +getChannelType() ChannelType
    }

    class InAppChannelStrategy {
        +send(Long, String, String) boolean
        +getChannelType() ChannelType
    }

    class NotificationRequest {
        -Long userId
        -String title
        -String body
        -List~ChannelType~ channels
    }

    class NotificationResponse {
        -Long userId
        -String title
        -List~ChannelResult~ results
    }

    class ChannelResult {
        -ChannelType channel
        -DeliveryStatus status
        -String reason
    }

    class User {
        -Long id
        -String name
        -String email
        -String phone
        -List~UserPreference~ preferences
    }

    class UserPreference {
        -Long id
        -User user
        -ChannelType channel
        -Boolean optedIn
    }

    class NotificationHistory {
        -Long id
        -Long userId
        -ChannelType channel
        -String title
        -String body
        -DeliveryStatus status
        -String reason
        -LocalDateTime createdAt
    }

    class ChannelType {
        <<enumeration>>
        EMAIL
        SMS
        PUSH
        IN_APP
    }

    class DeliveryStatus {
        <<enumeration>>
        SUCCESS
        FAILED
        SKIPPED
    }

    NotificationController --> NotificationService
    NotificationService --> NotificationHistoryService
    NotificationHistoryService --> NotificationHistoryRepository
    NotificationService --> ChannelStrategy
    NotificationService --> UserRepository
    NotificationService --> UserPreferenceRepository
    ChannelStrategy <|.. EmailChannelStrategy
    ChannelStrategy <|.. SmsChannelStrategy
    ChannelStrategy <|.. PushChannelStrategy
    ChannelStrategy <|.. InAppChannelStrategy
    NotificationService ..> NotificationRequest
    NotificationService ..> NotificationResponse
    NotificationResponse --> ChannelResult
    User --> UserPreference
```

---

## ER Diagram (Entity-Relationship)

```mermaid
erDiagram
    USERS {
        BIGINT id PK
        VARCHAR name
        VARCHAR email
        VARCHAR phone
    }

    USER_PREFERENCE {
        BIGINT id PK
        BIGINT user_id FK
        ENUM channel "EMAIL, SMS, PUSH, IN_APP"
        BOOLEAN opted_in
    }

    NOTIFICATION_HISTORY {
        BIGINT id PK
        BIGINT user_id FK
        ENUM channel "EMAIL, SMS, PUSH, IN_APP"
        VARCHAR title
        TEXT body
        ENUM status "SUCCESS, FAILED, SKIPPED"
        VARCHAR reason
        TIMESTAMP created_at
    }

    USERS ||--o{ USER_PREFERENCE : "has preferences"
    USERS ||--o{ NOTIFICATION_HISTORY : "has notifications"
```

---

## How to Build & Run

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.0+

### Step 1: Create MySQL Database

```sql
CREATE DATABASE notificationdb;
```

### Step 2: Configure Database (if needed)

Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/notificationdb
spring.datasource.username=root
spring.datasource.password=root
```

> **Note:** `ddl-auto` is set to `create` for easy evaluation — tables and seed data are recreated on each restart. For persistence across restarts, change `ddl-auto=create` to `ddl-auto=update` in `application.properties`.

### Step 3: Build the Project

```bash
mvn clean install
```

### Step 4: Run the Application

```bash
mvn spring-boot:run
```

The server starts at `http://localhost:8080`

---

## Running Unit Tests

```bash
mvn test
```

Tests cover:
- User not found scenario (404)
- Successful notification dispatch
- Opted-out channel is SKIPPED
- Mixed preferences (partial success)
- Default behavior when no preference exists
- History logging verification

---

## API Endpoint & Testing

### Endpoint

```
POST /api/notifications
Content-Type: application/json
```

### Request Body

```json
{
    "userId": 1,
    "title": "Order Confirmed",
    "body": "Your order #12345 has been placed successfully",
    "channels": ["EMAIL", "SMS", "PUSH"]
}
```

### Success Response (200 OK)

```json
{
    "userId": 1,
    "title": "Order Confirmed",
    "results": [
        {
            "channel": "EMAIL",
            "status": "SUCCESS"
        },
        {
            "channel": "SMS",
            "status": "SKIPPED",
            "reason": "User opted out of SMS"
        },
        {
            "channel": "PUSH",
            "status": "SUCCESS"
        }
    ]
}
```

---

## cURL Commands for Testing

### 1. Send Notification (Normal)

```bash
curl -X POST http://localhost:8080/api/notifications \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "title": "Order Confirmed",
    "body": "Your order has been placed",
    "channels": ["EMAIL", "SMS", "PUSH", "IN_APP"]
  }'
```

### 2. User Not Found (404)

```bash
curl -X POST http://localhost:8080/api/notifications \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 999,
    "title": "Test",
    "body": "Test body",
    "channels": ["EMAIL"]
  }'
```

### 3. Missing Required Fields (400)

```bash
curl -X POST http://localhost:8080/api/notifications \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "title": "",
    "body": "",
    "channels": []
  }'
```

### 4. Invalid Channel Type (400)

```bash
curl -X POST http://localhost:8080/api/notifications \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "title": "Test",
    "body": "Body",
    "channels": ["WHATSAPP"]
  }'
```

### 5. All Channels Opted Out — User 3

```bash
curl -X POST http://localhost:8080/api/notifications \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 3,
    "title": "Promo",
    "body": "50% off!",
    "channels": ["EMAIL", "SMS", "PUSH", "IN_APP"]
  }'
```

---

## Seed Data (Pre-loaded Users)

| User ID | Name | Email Opted | SMS Opted | Push Opted | In-App Opted |
|---|---|---|---|---|---|
| 1 | Rahul Sharma | ✅ | ❌ | ✅ | ✅ |
| 2 | Priya Verma | ✅ | ✅ | ❌ | ✅ |
| 3 | Amit Patel | ❌ | ❌ | ❌ | ❌ |

---

## Core Logic Flow

```
Request Received
      ↓
Validate fields (userId, title, body, channels)
      ↓ (invalid → 400 Bad Request)
Check user exists in DB
      ↓ (not found → 404 Not Found)
For each requested channel:
      ↓
  Check user's opt-in preference
      ↓
  Opted out? → SKIPPED (logged to history)
      ↓
  Opted in? → Dispatch via Strategy
      ↓
  Success → SUCCESS (logged)
  Error   → FAILED  (logged)
      ↓
Return aggregated response
```

---

## Author

Built as part of the Indigold Backend Engineering Internship Assignment.
