# Pastebin Lite (Spring Boot)

A lightweight Pastebin-like application built using Java and Spring Boot.
Users can create text pastes and share a link to view them.
Pastes may expire based on time-to-live (TTL) or view-count limits.

## Features
- Create a paste with text content
- Optional TTL (time-based expiry)
- Optional maximum view limit
- REST API and HTML-based paste viewing
- MySQL database persistence
- Deterministic time testing support

## Tech Stack
- Java 17
- Spring Boot
- Spring Data JPA (Hibernate)
- MySQL
- HikariCP
- Maven

## API Endpoints

### Health Check
GET /api/healthz

### Create Paste
POST /api/pastes

Request Body:
```json
{
  "content": "Hello World",
  "ttlSeconds": 60,
  "maxViews": 5
}
```

### Fetch Paste (JSON)
GET /api/pastes/{id}

### View Paste (HTML)
GET /p/{id}

## Database & Persistence
This project uses MySQL as the persistence layer.
Data is stored using Spring Data JPA and Hibernate.
Tables are auto-created on application startup.

## Running Locally

1. Clone the repository
2. Configure MySQL database
3. Update `application.properties` with DB credentials
4. Run the application as a Spring Boot application

The app will start at:
http://localhost:8080

## Notes
- Expired or view-limited pastes return HTTP 404.
- Paste content is rendered safely (no script execution).
- Deterministic expiry testing is supported using request header:
  x-test-now-ms
