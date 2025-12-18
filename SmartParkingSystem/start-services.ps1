# Start all backend services (Eureka, Gateway, Parking, Reservation, Notification)
# Optional: set these if you need email sending via Gmail
# $env:SMTP_USERNAME="elboudadilina2@gmail.com"
# $env:SMTP_PASSWORD="<votre_mot_de_passe_application_google>"

# Run from SmartParkingSystem directory

# Eureka (discovery)
Start-Process powershell -ArgumentList 'mvn -pl :discovery-server spring-boot:run' -NoNewWindow

# API Gateway
Start-Process powershell -ArgumentList 'mvn -pl :api-gateway spring-boot:run' -NoNewWindow

# Microservices
Start-Process powershell -ArgumentList 'mvn -pl :parking-service spring-boot:run' -NoNewWindow
Start-Process powershell -ArgumentList 'mvn -pl :reservation-service spring-boot:run' -NoNewWindow
Start-Process powershell -ArgumentList 'mvn -pl :notification-service spring-boot:run' -NoNewWindow
