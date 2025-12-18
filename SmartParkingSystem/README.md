# SmartParkingSystem

A multi-module Spring Boot project demonstrating a smart parking domain:
- parking-service: manages parkings and slots (H2 in-memory DB). Exposes REST endpoints and serves a small web UI.
- reservation-service: creates reservations and updates slot status in parking-service via OpenFeign.
- notification-service: placeholder module for notifications (not wired into the UI yet).

## Requirements
- Java 21 (Temurin recommended)
- Maven 3.9+
- Windows PowerShell or cmd

Verify:
```
java -version
mvn -version
```

## Module Ports
- parking-service: 8081
- reservation-service: 8082

## Data Persistence (H2)
By default this project is configured to use file-based H2 so data persists across restarts.

parking-service:
```
spring.datasource.url=jdbc:h2:file:./parkingdb;AUTO_SERVER=TRUE;DB_CLOSE_ON_EXIT=FALSE
```
reservation-service:
```
spring.datasource.url=jdbc:h2:file:./reservationdb;AUTO_SERVER=TRUE;DB_CLOSE_ON_EXIT=FALSE
```
Verification:
- Run parking-service, add a parking/slot from the UI, stop and restart parking-service, and confirm your data is still present.

## Common Issues: Freeing Ports on Windows
If a previous run is still occupying ports 8081/8082, free them:

1) Find the process IDs (PIDs):
```
netstat -ano | findstr :8081
netstat -ano | findstr :8082
```
2) Kill the processes by PID:
```
taskkill /PID <PID_FROM_8081> /F
taskkill /PID <PID_FROM_8082> /F
```
PowerShell alternative:
```
Get-NetTCPConnection -LocalPort 8081 | ForEach-Object { Stop-Process -Id $_.OwningProcess -Force }
Get-NetTCPConnection -LocalPort 8082 | ForEach-Object { Stop-Process -Id $_.OwningProcess -Force }
```

## Build and Test
Run all tests from project root:
```
mvn -U clean test
```
Run tests for a specific module:
```
mvn -pl :parking-service -am test
mvn -pl :reservation-service -am test
```

## Start Services (Recommended Flow)
Open two terminals at the project root.

Terminal A – parking-service (serves the UI):
```
mvn -pl :parking-service spring-boot:run
```
Then open the UI:
- http://localhost:8081/

Terminal B – reservation-service:
```
mvn -pl :reservation-service spring-boot:run
```

## Web UI Usage
The parking-service serves a minimal UI at http://localhost:8081/ that lets you:
- Select a parking and view its slots
- Reserve a slot (calls reservation-service, which updates the slot state in parking-service)
- Release a slot
- Add a new parking (name, address, capacity)
- Add a new slot for the selected parking (location)

If reservation-service port differs, edit:
```
reservation-service/src/main/resources/application.properties
```
- parking.service.url=http://localhost:8081
- server.port=8082

## REST Endpoints
parking-service (8081):
- GET /api/parkings (Spring Data REST)
- POST /api/parkings
- GET /api/slots?parkingId={id}
- GET /api/slots/{id}
- PATCH /api/slots/{id} { "status": "RESERVED|AVAILABLE" }
- POST /api/slots/{id}/status { "status": "RESERVED|AVAILABLE" } (fallback for clients without PATCH)

reservation-service (8082):
- POST /reservations
  - body: { slotId, parkingId?, user, startTime, endTime }
  - Validates slot availability through parking-service and updates its status to RESERVED.

### Email Flow (Notifications)
- After saving a reservation, reservation-service calls notification-service (8083) to send an email:
  - POST /notify/email with payload: `{ to: user, subject, message }`
- If `user` does not include `@`, email is skipped (logged as a debug note).
- If the email call fails, it is logged but does not break the reservation creation.
Verification:
1) Start notification-service on 8083 with valid SMTP credentials.
2) In the UI, put a real email in the "User" field and reserve an AVAILABLE slot.
3) Check your inbox and notification-service logs.

## Troubleshooting
- Tests pass but app fails to start: free ports 8081/8082 (see above).
- UI shows error when reserving: ensure reservation-service is running and parking.service.url points to 8081.
- PATCH not supported by HTTP client: we include feign-okhttp and a POST fallback (/api/slots/{id}/status).

## Paths
- UI files: parking-service/src/main/resources/static
- Config:
  - parking-service/src/main/resources/application.properties
  - reservation-service/src/main/resources/application.properties
- JPA entities:
  - parking-service/src/main/java/com/example/parkingservice/model
  - reservation-service/src/main/java/com/example/reservationservice/model

## Notes
- H2 console available:
  - parking-service: http://localhost:8081/h2-console (JDBC: jdbc:h2:mem:parkingdb)
  - reservation-service: http://localhost:8082/h2-console (JDBC: jdbc:h2:mem:reservationdb)
- Logging is set to DEBUG for easier tracing during development.

## Notification Service
- Port: 8083
- Purpose: send email (SMTP) and mock SMS via WebClient

Run:
```
mvn -pl :notification-service spring-boot:run
```

SMTP configuration (environment variables are recommended):
```
# PowerShell (example)
$env:SMTP_USERNAME="your_email@example.com"
$env:SMTP_PASSWORD="your_app_password"
mvn -pl :notification-service spring-boot:run
```
Properties used (see notification-service/src/main/resources/application.properties):
- spring.mail.host=smtp.gmail.com
- spring.mail.port=587
- spring.mail.username=${SMTP_USERNAME:}
- spring.mail.password=${SMTP_PASSWORD:}
- spring.mail.properties.mail.smtp.auth=true
- spring.mail.properties.mail.smtp.starttls.enable=true

Endpoints:
- POST http://localhost:8083/notify/email
  - body: `{ "to": "recipient@example.com", "subject": "Reservation confirmed", "message": "Your slot is reserved." }`
- POST http://localhost:8083/notify/sms (mock external call)

Integration:


- reservation-service triggers an email after a reservation is saved if `user` looks like an email address.


