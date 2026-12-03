
# ServeEase

ServeEase is a home-services marketplace that helps users find and book service providers.

## Technology Stack
- Java 21
- Spring Boot 4.1.3
- Maven
- MongoDB Atlas

## Phase 1 - Backend Setup
- Created Spring Boot backend.
- Configured MongoDB Atlas.
- Implemented backend health-check API.
- Implemented database connection-check API.

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | /api/health | Backend health check |
| GET | /api/health/database | MongoDB connection check |

## Run the Application

Set the MONGODB_URI environment variable.

Run:

```powershell
.\mvnw.cmd spring-boot:run
```
